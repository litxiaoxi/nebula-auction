package cn.litx.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "滑块验证请求对象")
public class CaptchaVerifyDTO {

    @Schema(description = "验证码唯一标识", example = "a1b2c3d4e5f6")
    private String captchaId;

    @JsonProperty("xPosition")
    @Schema(description = "用户拖动的X坐标(px)", example = "125")
    private Integer xPosition;
}
