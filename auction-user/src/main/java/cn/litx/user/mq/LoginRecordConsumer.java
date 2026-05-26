package cn.litx.user.mq;

import cn.litx.common.mq.LoginRecordMessage;
import cn.litx.common.mq.MqConstants;
import cn.litx.user.service.LoginRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LoginRecordConsumer {

    private final LoginRecordService loginRecordService;

    @RabbitListener(queues = MqConstants.QUEUE_LOGIN_RECORD)
    public void handle(LoginRecordMessage msg) {
        try {
            loginRecordService.recordLogin(msg.getUserId(), msg.getIpAddress(), msg.getDeviceInfo());
        } catch (Exception e) {
            log.error("MQ消费登录记录失败: userId={}", msg.getUserId(), e);
        }
    }
}
