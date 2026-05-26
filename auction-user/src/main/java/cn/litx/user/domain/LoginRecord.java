package cn.litx.user.domain;

import cn.litx.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("login_record")
@Schema(description = "用户登录记录")
public class LoginRecord extends BaseEntity {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "登录时间")
    private LocalDateTime loginTime;

    @Schema(description = "登录IP地址")
    private String ipAddress;

    @Schema(description = "设备信息(User-Agent)")
    private String deviceInfo;
}
