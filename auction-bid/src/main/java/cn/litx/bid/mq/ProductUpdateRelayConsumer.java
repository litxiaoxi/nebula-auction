package cn.litx.bid.mq;

import cn.litx.common.mq.MqConstants;
import cn.litx.common.mq.ProductUpdateRelayMessage;
import cn.litx.common.ws.WebSocketMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductUpdateRelayConsumer {

    private final SimpMessagingTemplate messagingTemplate;

    @RabbitListener(queues = MqConstants.QUEUE_PRODUCT_UPDATE_RELAY)
    public void handle(ProductUpdateRelayMessage msg) {
        try {
            if (msg.getProductId() == null) return;

            WebSocketMessage wsMsg = new WebSocketMessage();
            wsMsg.setType(WebSocketMessage.TYPE_PRODUCT_UPDATE);
            wsMsg.setProductId(msg.getProductId());
            wsMsg.setData(msg);
            messagingTemplate.convertAndSend("/topic/product/" + msg.getProductId(), wsMsg);
        } catch (Exception e) {
            log.error("WebSocket商品更新转发失败: productId={}", msg.getProductId(), e);
        }
    }
}
