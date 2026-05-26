package cn.litx.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "登录请求对象")
public class LoginDTO {
    @NotBlank(message = "邮箱不能为空")
    @Schema(description = "邮箱", example = "test@example.com")
    private String email;

    @NotBlank(message = "密码不能为空")
    @Schema(description = "密码", example = "123456")
    private String password;
}
