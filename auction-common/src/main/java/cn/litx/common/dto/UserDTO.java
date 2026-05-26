package cn.litx.common.dto;

import cn.litx.common.enums.UserRole;
import cn.litx.common.enums.UserStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户信息 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户信息传输对象")
public class UserDTO implements Serializable {
    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "密码 (仅用于内部注册/校验)")
    private String password;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "余额")
    private BigDecimal balance;

    @Schema(description = "角色: 0-普通用户, 1-管理员")
    private UserRole role;

    @Schema(description = "状态: 0-正常, 1-锁定")
    private UserStatus status;

    @Schema(description = "锁定时间（用于强制退出登录校验）")
    private LocalDateTime lockTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
