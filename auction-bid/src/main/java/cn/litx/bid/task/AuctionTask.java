package cn.litx.bid.task;

import cn.litx.bid.domain.BidRecord;
import cn.litx.bid.service.BidService;
import cn.litx.common.enums.IsRead;
import cn.litx.common.enums.NoticeType;
import cn.litx.common.enums.ProductStatus;
import cn.litx.common.mq.NoticeMessage;
import cn.litx.common.mq.MqConstants;
import cn.litx.common.api.OrderClient;
import cn.litx.common.api.ProductClient;
import cn.litx.common.api.UserClient;
import cn.litx.common.dto.ProductDTO;
import cn.litx.common.dto.UserDTO;
import cn.litx.common.utils.Result;
import cn.litx.common.ws.WebSocketMessage;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class AuctionTask {

    @Autowired
    private ProductClient productClient;
    @Autowired
    private BidService bidService;
    @Autowired
    private RabbitTemplate rabbitTemplate;
    @Autowired
    private UserClient userClient;
    @Autowired
    private OrderClient orderClient;
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final String BID_LOCK_PREFIX = "bid:lock:";

    /**
     * 每5秒检查一次已过期的竞拍商品
     */
    @Scheduled(fixedDelay = 1000)
    public void checkAuctionEnd() {
        log.info("开始检查竞拍结束商品...");
        
        // 1. 查询所有竞拍中的商品
        Result<List<ProductDTO>> result = productClient.listByStatus(ProductStatus.ON_AUCTION.getCode());
        if (result.getCode() != 200 || result.getData() == null) {
            return;
        }

        List<ProductDTO> products = result.getData();
        LocalDateTime now = LocalDateTime.now();

        for (ProductDTO product : products) {
            // 如果商品正在被出价（分布式锁存在），跳过，等待下次检查
            String lockKey = BID_LOCK_PREFIX + product.getId();
            if (Boolean.TRUE.equals(redisTemplate.hasKey(lockKey))) {
                continue;
            }

            if (now.isAfter(product.getEndTime())) {
                log.info("商品竞拍结束: {}", product.getName());
                
                // 3. 查找最高出价者
                LambdaQueryWrapper<BidRecord> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(BidRecord::getProductId, product.getId())
                       .orderByDesc(BidRecord::getBidPrice)
                       .last("LIMIT 1");
                
                BidRecord highestBid = bidService.getOne(wrapper);
                
                if (highestBid != null) {
                    // 先创建订单，成功后再修改商品状态（避免 Feign 异常导致状态与订单不一致）
                    try {
                        Result<Void> createOrderResult = orderClient.createOrder(
                                product.getId(),
                                highestBid.getUserId(),
                                highestBid.getBidPrice(),
                                product.getDeposit()
                        );
                        if (createOrderResult.getCode() != 200) {
                            log.error("创建订单失败，productId={}, userId={}, msg={}", product.getId(), highestBid.getUserId(), createOrderResult.getMsg());
                            continue;
                        }
                    } catch (Exception e) {
                        log.error("创建订单异常，productId={}, userId={}", product.getId(), highestBid.getUserId(), e);
                        continue;
                    }

                    // 订单创建成功，修改商品状态为已成交
                    Result<Void> updateStatusResult = productClient.updateStatus(product.getId(), ProductStatus.SOLD.getCode());
                    if (updateStatusResult.getCode() != 200) {
                        log.error("更新商品状态失败，productId={}, msg={}", product.getId(), updateStatusResult.getMsg());
                        continue;
                    }
                    
                    // 退还其他竞拍者的保证金
                    bidService.lambdaQuery()
                            .eq(BidRecord::getProductId, product.getId())
                            .ne(BidRecord::getUserId, highestBid.getUserId())
                            .list()
                            .stream()
                            .map(BidRecord::getUserId)
                            .distinct()
                            .forEach(userId -> {
                                try {
                                    Result<Void> refundResult = userClient.addBalance(
                                            userId,
                                            product.getDeposit(),
                                            2,
                                            product.getId(),
                                            null,
                                            "保证金退还 商品：" + product.getName()
                                    );
                                    if (refundResult.getCode() == 200) {
                                        log.info("保证金退还成功，userId={}, amount={}, product={}", userId, product.getDeposit(), product.getName());
                                    } else {
                                        log.error("保证金退还失败，userId={}, amount={}, product={}, msg={}", userId, product.getDeposit(), product.getName(), refundResult.getMsg());
                                    }
                                } catch (Exception e) {
                                    log.error("保证金退还异常，userId={}, amount={}, product={}", userId, product.getDeposit(), product.getName(), e);
                                }
                            });

                    // 发送通知 (MQ异步)
                    Result<UserDTO> userResult = userClient.getUserInfo(highestBid.getUserId());
                    if (userResult.getCode() == 200 && userResult.getData() != null) {
                        UserDTO buyer = userResult.getData();
                        String title = "【竞拍成功】订单已生成";
                        String content = "尊敬的" + buyer.getNickname() + "，恭喜您以 " + highestBid.getBidPrice() + " 元成功竞拍到商品：" + product.getName() + "。系统已为您生成订单，请尽快前往个人中心支付订单。";

                        rabbitTemplate.convertAndSend(MqConstants.TOPIC_EXCHANGE, MqConstants.ROUTING_NOTICE,
                                NoticeMessage.builder()
                                        .userId(highestBid.getUserId())
                                        .userEmail(buyer.getEmail())
                                        .title(title)
                                        .content(content)
                                        .type(NoticeType.BID_WIN.getCode())
                                        .isRead(IsRead.UNREAD.getCode())
                                        .build());
                    }
                    log.info("商品 {} 已成交，获胜者 ID: {}", product.getName(), highestBid.getUserId());
                    pushAuctionEnd(product.getId(), ProductStatus.SOLD.getCode(), highestBid.getUserId(), highestBid.getBidPrice());
                } else {
                    // 无人出价，流拍
                    Result<Void> updateStatusResult = productClient.updateStatus(product.getId(), ProductStatus.UNSOLD.getCode());
                    if (updateStatusResult.getCode() != 200) {
                        log.error("更新商品状态失败，productId={}, msg={}", product.getId(), updateStatusResult.getMsg());
                        continue;
                    }
                    
                    // 无人出价，但可能有点击竞拍（已交保证金但未实际出价？不对，出价才会交保证金）
                    // 理论上这里 highestBid 为 null 说明没有任何人出价，也就没人交保证金
                    log.info("商品 {} 无人出价，已流拍", product.getName());
                    pushAuctionEnd(product.getId(), ProductStatus.UNSOLD.getCode(), null, null);
                }
            }
        }
    }

    private void pushAuctionEnd(Long productId, int status, Long winnerId, java.math.BigDecimal finalPrice) {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("status", status);
            data.put("winnerId", winnerId);
            data.put("finalPrice", finalPrice);

            WebSocketMessage wsMsg = new WebSocketMessage();
            wsMsg.setType(WebSocketMessage.TYPE_AUCTION_END);
            wsMsg.setProductId(productId);
            wsMsg.setData(data);
            messagingTemplate.convertAndSend("/topic/product/" + productId, wsMsg);
        } catch (Exception ignored) {
        }
    }
}
