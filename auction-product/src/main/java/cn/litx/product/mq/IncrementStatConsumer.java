package cn.litx.product.mq;

import cn.litx.common.mq.IncrementStatMessage;
import cn.litx.common.mq.MqConstants;
import cn.litx.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class IncrementStatConsumer {

    private final ProductService productService;

    @RabbitListener(queues = MqConstants.QUEUE_INCREMENT_STAT)
    public void handle(IncrementStatMessage msg) {
        try {
            productService.incrementStat(msg.getProductId(), msg.getField(), msg.getDelta());
        } catch (Exception e) {
            log.error("MQ消费增量统计失败: productId={}, field={}", msg.getProductId(), msg.getField(), e);
        }
    }
}
