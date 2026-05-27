package cn.litx.bid.mq;

import cn.litx.common.mq.MqConstants;
import cn.litx.common.mq.NoticeMessage;
import cn.litx.common.ws.WebSocketMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NoticeRelayConsumer {

    private final SimpMessagingTemplate messagingTemplate;

    @RabbitListener(queues = MqConstants.QUEUE_NOTICE_WEBSOCKET_RELAY)
    public void handle(NoticeMessage msg) {
        try {
            WebSocketMessage wsMsg = new WebSocketMessage();
            wsMsg.setType(WebSocketMessage.TYPE_NOTIFICATION);
            wsMsg.setUserId(msg.getUserId());
            wsMsg.setData(msg);
            messagingTemplate.convertAndSend("/topic/notifications/" + msg.getUserId(), wsMsg);
        } catch (Exception e) {
            log.error("WebSocket通知转发失败: userId={}, title={}", msg.getUserId(), msg.getTitle(), e);
        }
    }
}
