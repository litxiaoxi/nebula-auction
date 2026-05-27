package cn.litx.bid.service;

import cn.litx.bid.domain.BidRecord;
import cn.litx.bid.mapper.BidRecordMapper;
import cn.litx.common.api.ProductClient;
import cn.litx.common.api.UserClient;
import cn.litx.common.dto.ProductDTO;
import cn.litx.common.dto.UserDTO;
import cn.litx.common.mq.IncrementStatMessage;
import cn.litx.common.mq.MqConstants;
import cn.litx.common.utils.Result;
import cn.litx.common.ws.WebSocketMessage;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class BidService extends ServiceImpl<BidRecordMapper, BidRecord> {

    @Autowired
    private ProductClient productClient;
    @Autowired
    private UserClient userClient;
    @Autowired
    private StringRedisTemplate redisTemplate;
    @Autowired
    private RabbitTemplate rabbitTemplate;
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    private static final String LOCK_PREFIX = "bid:lock:";

    public List<BidRecord> listRecordsWithNickname(Long productId) {
        LambdaQueryWrapper<BidRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BidRecord::getProductId, productId)
                .orderByDesc(BidRecord::getBidTime);
        List<BidRecord> records = this.list(wrapper);
        
        for (BidRecord record : records) {
            Result<UserDTO> userResult = userClient.getUserInfo(record.getUserId());
            if (userResult.getCode() == 200 && userResult.getData() != null) {
                record.setNickname(userResult.getData().getNickname());
            }
        }
        return records;
    }

    @Transactional
    public Result<Void> doBid(Long productId, Long userId, BigDecimal bidPrice) {
        String lockKey = LOCK_PREFIX + productId;
        Boolean lock = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 5, TimeUnit.SECONDS);
        
        if (Boolean.FALSE.equals(lock)) {
            return Result.error("竞拍激烈，请稍后再试");
        }

        try {
            // 1. 获取商品详情
            Result<ProductDTO> productResult = productClient.getProductDetail(productId);
            if (productResult.getCode() != 200 || productResult.getData() == null) {
                return Result.error("商品不存在");
            }
            ProductDTO product = productResult.getData();

            // 2. 校验状态与时间
//            if (product.getStatus() != ProductStatus.ON_AUCTION) {
//                return Result.error("不在竞拍时间内");
//            }
            LocalDateTime now = LocalDateTime.now();
            if (now.isBefore(product.getStartTime()) || now.isAfter(product.getEndTime())) {
                return Result.error("不在竞拍时间内");
            }

            // 3. 校验加价幅度
            BigDecimal minBid = product.getCurrentPrice();
            if (product.getBidIncrement() != null) {
                minBid = product.getCurrentPrice().add(product.getBidIncrement());
            }
            if (bidPrice.compareTo(minBid) < 0) {
                return Result.error("出价不得低于当前价 + 加价幅度（¥" + minBid + "）");
            }

            // 4. 校验并扣减/冻结保证金 (首次出价扣减保证金)
            Long count = this.lambdaQuery()
                    .eq(BidRecord::getProductId, productId)
                    .eq(BidRecord::getUserId, userId)
                    .count();
            
            if (count == 0) {
                // 首次出价，扣减保证金
                Result<Void> reduceResult = userClient.reduceBalance(
                        userId,
                        product.getDeposit(),
                        1,
                        productId,
                        null,
                        "商品保证金冻结：" + product.getName()
                );
                if (reduceResult.getCode() != 200) {
                    return Result.error("扣减保证金失败：" + reduceResult.getMsg());
                }
            }

            // 5. 记录出价
            BidRecord record = new BidRecord();
            record.setProductId(productId);
            record.setUserId(userId);
            record.setBidPrice(bidPrice);
            record.setBidTime(now);
            this.save(record);

            // 6. 更新商品当前价
            productClient.updateCurrentPrice(productId, bidPrice);

            // 7. 更新统计数据 (MQ异步)
            try {
                rabbitTemplate.convertAndSend(MqConstants.TOPIC_EXCHANGE, MqConstants.ROUTING_INCREMENT_STAT,
                        new IncrementStatMessage(productId, "bidCount", 1));
                if (count == 0) {
                    rabbitTemplate.convertAndSend(MqConstants.TOPIC_EXCHANGE, MqConstants.ROUTING_INCREMENT_STAT,
                            new IncrementStatMessage(productId, "bidderCount", 1));
                }
            } catch (Exception ignored) {
            }

            LocalDateTime endTime = product.getEndTime();
            int delaySeconds = product.getDelaySeconds() != null ? product.getDelaySeconds() : 120;
            boolean delayed = false;
            LocalDateTime newEndTime = endTime;
            if (endTime != null && !now.isBefore(endTime.minusSeconds(delaySeconds))) {
                LocalDateTime delayNow = LocalDateTime.now();
                newEndTime = delayNow.plusSeconds(delaySeconds);
                long endTimeMillis = newEndTime
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli();
                productClient.updateEndTime(productId, endTimeMillis);
                delayed = true;
            }

            try {
                Map<String, Object> bidData = new HashMap<>();
                bidData.put("bidId", record.getId());
                bidData.put("userId", userId);
                bidData.put("bidPrice", bidPrice);
                bidData.put("bidTime", record.getBidTime().toString());
                bidData.put("currentPrice", bidPrice);
                bidData.put("bidCount", product.getBidCount() != null ? product.getBidCount() + 1 : 1);
                bidData.put("bidderCount", product.getBidderCount() != null ? (count == 0 ? product.getBidderCount() + 1 : product.getBidderCount()) : 1);
                if (delayed) {
                    bidData.put("newEndTime", newEndTime.toString());
                }

                WebSocketMessage wsMsg = new WebSocketMessage();
                wsMsg.setType(WebSocketMessage.TYPE_BID);
                wsMsg.setProductId(productId);
                wsMsg.setData(bidData);
                messagingTemplate.convertAndSend("/topic/product/" + productId, wsMsg);
            } catch (Exception ignored) {
            }

            return Result.success();
        } finally {
            redisTemplate.delete(lockKey);
        }
    }
}
