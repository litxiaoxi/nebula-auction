package cn.litx.common.mq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OperationLogMessage implements Serializable {
    private Long userId;
    private String username;
    private String operation;
    private String description;
    private Long targetId;
    private String targetType;
    private String ipAddress;
}
