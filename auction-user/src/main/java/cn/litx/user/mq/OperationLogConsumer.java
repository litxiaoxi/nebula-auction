package cn.litx.user.mq;

import cn.litx.common.mq.MqConstants;
import cn.litx.common.mq.OperationLogMessage;
import cn.litx.user.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OperationLogConsumer {

    private final OperationLogService operationLogService;

    @RabbitListener(queues = MqConstants.QUEUE_OPERATION_LOG)
    public void handle(OperationLogMessage msg) {
        try {
            operationLogService.record(
                    msg.getUserId(),
                    msg.getUsername(),
                    msg.getOperation(),
                    msg.getDescription(),
                    msg.getTargetId(),
                    msg.getTargetType(),
                    msg.getIpAddress()
            );
        } catch (Exception e) {
            log.error("MQ消费操作日志失败: userId={}, operation={}", msg.getUserId(), msg.getOperation(), e);
        }
    }
}
