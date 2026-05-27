package cn.litx.auth.controller;

import cn.litx.auth.dto.LoginDTO;
import cn.litx.auth.dto.RegisterDTO;
import cn.litx.auth.service.AuthService;
import cn.litx.common.utils.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "认证中心", description = "处理用户注册、登录及验证码逻辑")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "获取邮箱验证码")
    @GetMapping("/code")
    public Result<Void> sendCode(@RequestParam("email") String email) {
        return authService.sendCode(email);
    }

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO registerDTO) {
        return authService.register(registerDTO);
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<String> login(@Valid @RequestBody LoginDTO loginDTO, HttpServletRequest request) {
        return authService.login(loginDTO, request);
    }

    @Operation(summary = "修改密码")
    @PutMapping("/changePassword")
    public Result<Void> changePassword(@RequestHeader("userId") Long userId,
                                       @RequestParam("oldPassword") String oldPassword,
                                       @RequestParam("newPassword") String newPassword) {
        return authService.changePassword(userId, oldPassword, newPassword);
    }

    @Operation(summary = "修改邮箱")
    @PutMapping("/changeEmail")
    public Result<Void> changeEmail(@RequestHeader("userId") Long userId,
                                    @RequestParam("password") String password,
                                    @RequestParam("newEmail") String newEmail,
                                    @RequestParam("code") String code) {
        return authService.changeEmail(userId, password, newEmail, code);
    }

    @Operation(summary = "忘记密码 - 通过邮箱验证码重置密码")
    @PostMapping("/resetPassword")
    public Result<Void> resetPassword(@RequestParam("email") String email,
                                      @RequestParam("code") String code,
                                      @RequestParam("newPassword") String newPassword,
                                      @RequestParam(value = "captchaId", required = false) String captchaId) {
        return authService.resetPassword(email, code, newPassword, captchaId);
    }
}
