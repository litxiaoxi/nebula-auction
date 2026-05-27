package cn.litx.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "滑块验证码响应对象")
public class CaptchaVO {

    @Schema(description = "验证码唯一标识", example = "a1b2c3d4e5f6")
    private String captchaId;

    @Schema(description = "背景图片(Base64编码的PNG)", example = "iVBORw0KGgo...")
    private String bgImage;

    @Schema(description = "滑块缺口的Y坐标(前端定位用)", example = "65")
    private Integer sliderY;
}
