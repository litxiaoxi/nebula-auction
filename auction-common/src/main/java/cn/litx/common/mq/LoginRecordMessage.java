package cn.litx.common.mq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRecordMessage implements Serializable {
    private Long userId;
    private String ipAddress;
    private String deviceInfo;
}
