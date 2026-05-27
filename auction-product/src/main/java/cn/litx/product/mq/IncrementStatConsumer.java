package cn.litx.product.mq;

import cn.litx.common.mq.IncrementStatMessage;
import cn.litx.common.mq.MqConstants;
import cn.litx.common.mq.ProductStatsRelayMessage;
import cn.litx.product.domain.Product;
import cn.litx.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class IncrementStatConsumer {

    private final ProductService productService;
    private final RabbitTemplate rabbitTemplate;

    @RabbitListener(queues = MqConstants.QUEUE_INCREMENT_STAT)
    public void handle(IncrementStatMessage msg) {
        try {
            productService.incrementStat(msg.getProductId(), msg.getField(), msg.getDelta());

            Product product = productService.getById(msg.getProductId());
            if (product == null) return;

            ProductStatsRelayMessage relay = new ProductStatsRelayMessage();
            relay.setProductId(product.getId());
            relay.setBidCount(product.getBidCount());
            relay.setBidderCount(product.getBidderCount());
            relay.setViewCount(product.getViewCount());
            relay.setFavoriteCount(product.getFavoriteCount());
            relay.setCurrentPrice(product.getCurrentPrice());
            relay.setEndTime(product.getEndTime());

            rabbitTemplate.convertAndSend(MqConstants.TOPIC_EXCHANGE, MqConstants.ROUTING_PRODUCT_STATS_RELAY, relay);
        } catch (Exception e) {
            log.error("MQ消费增量统计失败: productId={}, field={}", msg.getProductId(), msg.getField(), e);
        }
    }
}
