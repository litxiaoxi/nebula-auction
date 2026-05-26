package cn.litx.user.service;

import cn.litx.common.mq.IncrementStatMessage;
import cn.litx.common.mq.MqConstants;
import cn.litx.user.domain.BrowseHistory;
import cn.litx.user.mapper.BrowseHistoryMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class BrowseHistoryService extends ServiceImpl<BrowseHistoryMapper, BrowseHistory> {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void record(Long userId, Long productId, String productName, String productImage,
                       BigDecimal productPrice, Integer productStatus) {
        this.remove(new LambdaQueryWrapper<BrowseHistory>()
                .eq(BrowseHistory::getUserId, userId)
                .eq(BrowseHistory::getProductId, productId));
        BrowseHistory h = new BrowseHistory();
        h.setUserId(userId);
        h.setProductId(productId);
        h.setProductName(productName);
        h.setProductImage(productImage);
        h.setProductPrice(productPrice);
        h.setProductStatus(productStatus);
        this.save(h);
        try {
            rabbitTemplate.convertAndSend(MqConstants.TOPIC_EXCHANGE, MqConstants.ROUTING_INCREMENT_STAT,
                    new IncrementStatMessage(productId, "viewCount", 1));
        } catch (Exception ignored) {}
    }

    public Map<String, Object> listByUserId(Long userId, int page, int pageSize) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(pageSize, 1), 100);
        LambdaQueryWrapper<BrowseHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BrowseHistory::getUserId, userId)
                .orderByDesc(BrowseHistory::getCreateTime);
        Page<BrowseHistory> p = new Page<>(safePage, safeSize);
        Page<BrowseHistory> result = this.baseMapper.selectPage(p, wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("records", result.getRecords());
        map.put("total", result.getTotal());
        map.put("page", safePage);
        map.put("pageSize", safeSize);
        return map;
    }

    public void removeByIdAndUser(Long id, Long userId) {
        this.remove(new LambdaQueryWrapper<BrowseHistory>()
                .eq(BrowseHistory::getId, id)
                .eq(BrowseHistory::getUserId, userId));
    }

    public void clearByUser(Long userId) {
        this.remove(new LambdaQueryWrapper<BrowseHistory>()
                .eq(BrowseHistory::getUserId, userId));
    }
}
