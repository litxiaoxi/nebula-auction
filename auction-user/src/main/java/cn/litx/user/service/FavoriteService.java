package cn.litx.user.service;

import cn.litx.common.mq.IncrementStatMessage;
import cn.litx.common.mq.MqConstants;
import cn.litx.user.domain.Favorite;
import cn.litx.user.mapper.FavoriteMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class FavoriteService extends ServiceImpl<FavoriteMapper, Favorite> {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public boolean isFavorited(Long userId, Long productId) {
        return this.count(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getProductId, productId)) > 0;
    }

    public Favorite add(Long userId, Long productId, String productName, String productImage,
                        java.math.BigDecimal productPrice, Integer productStatus) {
        Favorite f = new Favorite();
        f.setUserId(userId);
        f.setProductId(productId);
        f.setProductName(productName);
        f.setProductImage(productImage);
        f.setProductPrice(productPrice);
        f.setProductStatus(productStatus);
        this.save(f);
        try {
            rabbitTemplate.convertAndSend(MqConstants.TOPIC_EXCHANGE, MqConstants.ROUTING_INCREMENT_STAT,
                    new IncrementStatMessage(productId, "favoriteCount", 1));
        } catch (Exception ignored) {}
        return f;
    }

    public void remove(Long userId, Long productId) {
        this.remove(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getProductId, productId));
        try {
            rabbitTemplate.convertAndSend(MqConstants.TOPIC_EXCHANGE, MqConstants.ROUTING_INCREMENT_STAT,
                    new IncrementStatMessage(productId, "favoriteCount", -1));
        } catch (Exception ignored) {}
    }

    public Map<String, Object> listByUserId(Long userId, int page, int pageSize) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(pageSize, 1), 100);
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
                .orderByDesc(Favorite::getCreateTime);
        Page<Favorite> p = new Page<>(safePage, safeSize);
        Page<Favorite> result = this.baseMapper.selectPage(p, wrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("records", result.getRecords());
        map.put("total", result.getTotal());
        map.put("page", safePage);
        map.put("pageSize", safeSize);
        return map;
    }
}
