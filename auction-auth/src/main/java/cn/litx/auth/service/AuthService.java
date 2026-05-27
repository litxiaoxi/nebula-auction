package cn.litx.auth.service;

import cn.litx.auth.dto.LoginDTO;
import cn.litx.auth.dto.RegisterDTO;
import cn.litx.common.mq.LoginRecordMessage;
import cn.litx.common.mq.MqConstants;
import cn.litx.common.api.NoticeClient;
import cn.litx.common.api.UserClient;
import cn.litx.common.dto.EmailDTO;
import cn.litx.common.dto.UserDTO;
import cn.litx.common.enums.UserStatus;
import cn.litx.common.utils.JwtUtil;
import cn.litx.common.utils.PasswordUtil;
import cn.litx.common.utils.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final StringRedisTemplate redisTemplate;
    private final NoticeClient noticeClient;
    private final UserClient userClient;
    private final JwtUtil jwtUtil;
    private final RabbitTemplate rabbitTemplate;
    private final CaptchaService captchaService;

    private static final String CODE_PREFIX = "auth:code:";

    public Result<Void> sendCode(String email) {
        // 1. 生成6位验证码
        String code = String.format("%06d", new Random().nextInt(1000000));
        
        // 2. 存入Redis，过期时间5分钟
        redisTemplate.opsForValue().set(CODE_PREFIX + email, code, 5, TimeUnit.MINUTES);
        
        // 3. 调用通知服务发送邮件
        EmailDTO emailDTO = EmailDTO.builder()
                .to(email)
                .subject("【在线拍卖系统】验证码")
                .content("您的验证码为：" + code + "，有效期5分钟。如非本人操作请忽略。")
                .build();
        
        return noticeClient.sendEmail(emailDTO);
    }

    public Result<Void> register(RegisterDTO registerDTO) {
        // 0. 校验滑块验证码
        if (!captchaService.isCaptchaPassed(registerDTO.getCaptchaId())) {
            return Result.error("请先完成滑块验证");
        }

        // 1. 校验验证码
        String cacheCode = redisTemplate.opsForValue().get(CODE_PREFIX + registerDTO.getEmail());
        if (cacheCode == null || !cacheCode.equals(registerDTO.getCode())) {
            return Result.error("验证码错误或已过期");
        }
        
        // 2. 调用用户服务注册
        UserDTO userDTO = UserDTO.builder()
                .email(registerDTO.getEmail())
                .password(registerDTO.getPassword())
                .nickname(registerDTO.getNickname())
                .build();
        
        Result<Void> result = userClient.register(userDTO);
        if (result.getCode() == 200) {
            redisTemplate.delete(CODE_PREFIX + registerDTO.getEmail());
            captchaService.consumeCaptchaPass(registerDTO.getCaptchaId());
        }
        return result;
    }

    public Result<String> login(LoginDTO loginDTO, HttpServletRequest request) {
        // 0. 校验滑块验证码
        if (!captchaService.isCaptchaPassed(loginDTO.getCaptchaId())) {
            return Result.error("请先完成滑块验证");
        }

        // 1. 获取用户信息
        Result<UserDTO> result = userClient.getByEmail(loginDTO.getEmail());
        if (result.getCode() != 200 || result.getData() == null) {
            return Result.error("用户不存在");
        }

        UserDTO user = result.getData();

        // 2. 检查账户状态
        if (user.getStatus() != null && user.getStatus() == UserStatus.LOCKED) {
            return Result.error("账户已被锁定，请联系管理员");
        }

        // 3. 校验密码
        if (!PasswordUtil.matches(loginDTO.getPassword(), user.getPassword())) {
            return Result.error("密码错误");
        }

        // 4. 生成Token
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("email", user.getEmail());
        claims.put("role", user.getRole().getCode());

        String token = jwtUtil.createToken(claims);

        // 消费验证码通过凭证，防止重放
        captchaService.consumeCaptchaPass(loginDTO.getCaptchaId());

        // 5. 记录登录信息
        try {
            String ip = request.getHeader("X-Forwarded-For");
            if (ip == null || ip.isBlank()) {
                ip = request.getHeader("X-Real-IP");
            }
            if (ip == null || ip.isBlank()) {
                ip = request.getRemoteAddr();
            }
            String userAgent = request.getHeader("User-Agent");
            if (userAgent != null && userAgent.length() > 500) {
                userAgent = userAgent.substring(0, 500);
            }
            rabbitTemplate.convertAndSend(MqConstants.TOPIC_EXCHANGE, MqConstants.ROUTING_LOGIN_RECORD,
                    new LoginRecordMessage(user.getId(), ip, userAgent));
        } catch (Exception ignored) {
        }

        return Result.success(token);
    }

    public Result<Void> changePassword(Long userId, String oldPassword, String newPassword) {
        Result<UserDTO> result = userClient.getUserInfo(userId);
        if (result.getCode() != 200 || result.getData() == null) {
            return Result.error("用户不存在");
        }
        UserDTO user = result.getData();
        if (!PasswordUtil.matches(oldPassword, user.getPassword())) {
            return Result.error("原密码错误");
        }
        return userClient.updatePassword(userId, newPassword);
    }

    public Result<Void> changeEmail(Long userId, String password, String newEmail, String code) {
        Result<UserDTO> result = userClient.getUserInfo(userId);
        if (result.getCode() != 200 || result.getData() == null) {
            return Result.error("用户不存在");
        }
        UserDTO user = result.getData();
        if (!PasswordUtil.matches(password, user.getPassword())) {
            return Result.error("密码错误");
        }
        String cacheCode = redisTemplate.opsForValue().get(CODE_PREFIX + newEmail);
        if (cacheCode == null || !cacheCode.equals(code)) {
            return Result.error("验证码错误或已过期");
        }
        Result<Void> updateResult = userClient.updateEmail(userId, newEmail);
        if (updateResult.getCode() == 200) {
            redisTemplate.delete(CODE_PREFIX + newEmail);
        }
        return updateResult;
    }

    public Result<Void> resetPassword(String email, String code, String newPassword, String captchaId) {
        // 0. 校验滑块验证码
        if (!captchaService.isCaptchaPassed(captchaId)) {
            return Result.error("请先完成滑块验证");
        }

        String cacheCode = redisTemplate.opsForValue().get(CODE_PREFIX + email);
        if (cacheCode == null || !cacheCode.equals(code)) {
            return Result.error("验证码错误或已过期");
        }

        Result<UserDTO> result = userClient.getByEmail(email);
        if (result.getCode() != 200 || result.getData() == null) {
            return Result.error("该邮箱未注册");
        }

        UserDTO user = result.getData();
        Result<Void> updateResult = userClient.updatePassword(user.getId(), newPassword);
        if (updateResult.getCode() == 200) {
            redisTemplate.delete(CODE_PREFIX + email);
            captchaService.consumeCaptchaPass(captchaId);
        }
        return updateResult;
    }
}
