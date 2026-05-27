package cn.litx.notice.mq;

import cn.litx.common.enums.IsRead;
import cn.litx.common.enums.NoticeType;
import cn.litx.common.mq.MqConstants;
import cn.litx.common.mq.NoticeMessage;
import cn.litx.notice.domain.Notification;
import cn.litx.notice.service.MailService;
import cn.litx.notice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Component
@RequiredArgsConstructor
public class NoticeConsumer {

    private final NotificationService notificationService;
    private final MailService mailService;
    private final RabbitTemplate rabbitTemplate;

    @RabbitListener(queues = MqConstants.QUEUE_NOTICE)
    public void handle(NoticeMessage msg) {
        try {
            String content = msg.getContent() != null ? msg.getContent() : "";
            if (msg.getNickname() != null) {
                content = content.replace("{nickname}", msg.getNickname());
            }

            Notification notification = new Notification();
            notification.setUserId(msg.getUserId());
            notification.setTitle(msg.getTitle());
            notification.setContent(content);
            if (msg.getType() != null) {
                notification.setType(NoticeType.fromCode(msg.getType()));
            }
            if (msg.getIsRead() != null) {
                notification.setIsRead(IsRead.fromCode(msg.getIsRead()));
            }
            notificationService.save(notification);

            if (msg.getUserEmail() != null && !msg.getUserEmail().isBlank()) {
                mailService.sendSimpleMail(msg.getUserEmail(), msg.getTitle(), content);
            }

            msg.setId(notification.getId());
            msg.setCreateTime(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            rabbitTemplate.convertAndSend(MqConstants.TOPIC_EXCHANGE, MqConstants.ROUTING_NOTICE_WEBSOCKET_RELAY, msg);
        } catch (Exception e) {
            log.error("MQ消费通知失败: userId={}, title={}", msg.getUserId(), msg.getTitle(), e);
        }
    }
}
