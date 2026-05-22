package cn.litx.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 邮件发送 DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "邮件发送请求参数")
public class EmailDTO implements Serializable {
    @Schema(description = "接收者邮箱", example = "test@example.com")
    private String to;

    @Schema(description = "邮件主题", example = "验证码")
    private String subject;

    @Schema(description = "邮件内容", example = "您的验证码是 123456")
    private String content;
}
