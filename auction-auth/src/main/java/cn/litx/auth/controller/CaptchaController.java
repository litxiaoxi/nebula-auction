package cn.litx.auth.controller;

import cn.litx.auth.dto.CaptchaVO;
import cn.litx.auth.dto.CaptchaVerifyDTO;
import cn.litx.auth.service.CaptchaService;
import cn.litx.common.utils.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "验证码", description = "处理滑块验证码生成与校验")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class CaptchaController {

    private final CaptchaService captchaService;

    @Operation(summary = "获取滑块验证码")
    @GetMapping("/captcha")
    public Result<CaptchaVO> getCaptcha() {
        return Result.success(captchaService.generateCaptcha());
    }

    @Operation(summary = "校验滑块位置")
    @PostMapping("/captcha/verify")
    public Result<Map<String, Object>> verifyCaptcha(@RequestBody CaptchaVerifyDTO dto) {
        return captchaService.verifyCaptcha(dto.getCaptchaId(), dto.getXPosition());
    }
}
