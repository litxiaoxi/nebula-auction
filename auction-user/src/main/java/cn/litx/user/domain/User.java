package cn.litx.user.domain;

import cn.litx.common.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import cn.litx.common.enums.UserRole;
import cn.litx.common.enums.UserStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
@Schema(description = "用户信息")
public class User extends BaseEntity {

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "密码")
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
}
