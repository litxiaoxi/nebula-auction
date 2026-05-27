package cn.litx.auth.service;

import cn.litx.auth.dto.CaptchaVO;
import cn.litx.common.utils.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class CaptchaService {

    private final StringRedisTemplate redisTemplate;

    private static final String CAPTCHA_PREFIX = "auth:captcha:";
    private static final String CAPTCHA_PASS_PREFIX = "auth:captcha:pass:";
    private static final int CAPTCHA_TTL = 2;
    private static final int PASS_TTL = 5;
    private static final int TOLERANCE = 5;

    private static final int CANVAS_WIDTH = 300;
    private static final int CANVAS_HEIGHT = 150;
    private static final int PIECE_SIZE = 50;
    private static final int MIN_X = 40;
    private static final int MAX_X = 210;

    public CaptchaVO generateCaptcha() {
        String captchaId = UUID.randomUUID().toString().replace("-", "");
        int secretX = ThreadLocalRandom.current().nextInt(MIN_X, MAX_X + 1);
        int sliderY = ThreadLocalRandom.current().nextInt(10, 91);

        redisTemplate.opsForValue().set(CAPTCHA_PREFIX + captchaId,
                String.valueOf(secretX), CAPTCHA_TTL, TimeUnit.MINUTES);

        String base64Image = generateBase64Image(secretX, sliderY);

        CaptchaVO vo = new CaptchaVO();
        vo.setCaptchaId(captchaId);
        vo.setBgImage(base64Image);
        vo.setSliderY(sliderY);
        return vo;
    }

    public Result<Map<String, Object>> verifyCaptcha(String captchaId, Integer userX) {
        if (captchaId == null || captchaId.isBlank() || userX == null) {
            return Result.error("参数不完整");
        }

        String storedX = redisTemplate.opsForValue().get(CAPTCHA_PREFIX + captchaId);
        if (storedX == null) {
            return Result.error("验证码已过期，请刷新重试");
        }

        int secretX = Integer.parseInt(storedX);

        if (Math.abs(userX - secretX) > TOLERANCE) {
            redisTemplate.delete(CAPTCHA_PREFIX + captchaId);
            return Result.error(400, "验证失败，请重试");
        }

        redisTemplate.delete(CAPTCHA_PREFIX + captchaId);
        redisTemplate.opsForValue().set(CAPTCHA_PASS_PREFIX + captchaId, "1", PASS_TTL, TimeUnit.MINUTES);

        return Result.success(Map.of("success", true, "captchaId", captchaId));
    }

    public boolean isCaptchaPassed(String captchaId) {
        if (captchaId == null || captchaId.isBlank()) {
            return false;
        }
        return Boolean.TRUE.equals(redisTemplate.hasKey(CAPTCHA_PASS_PREFIX + captchaId));
    }

    public void consumeCaptchaPass(String captchaId) {
        if (captchaId != null && !captchaId.isBlank()) {
            redisTemplate.delete(CAPTCHA_PASS_PREFIX + captchaId);
        }
    }

    private String generateBase64Image(int cutoutX, int cutoutY) {
        BufferedImage image = new BufferedImage(CANVAS_WIDTH, CANVAS_HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Gradient background
            GradientPaint gradient = new GradientPaint(0, 0, new Color(240, 240, 255),
                    300, 150, new Color(190, 210, 240));
            g.setPaint(gradient);
            g.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

            // Grid pattern
            g.setColor(new Color(210, 210, 225, 180));
            g.setStroke(new BasicStroke(1f));
            for (int x = 20; x < CANVAS_WIDTH; x += 20) {
                g.drawLine(x, 0, x, CANVAS_HEIGHT);
            }
            for (int y = 20; y < CANVAS_HEIGHT; y += 20) {
                g.drawLine(0, y, CANVAS_WIDTH, y);
            }

            // Draw the cutout rectangle with dashed border
            g.setColor(new Color(225, 225, 240));
            g.fillRect(cutoutX, cutoutY, PIECE_SIZE, PIECE_SIZE);

            g.setColor(new Color(102, 126, 234));
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10f, new float[]{6f, 4f}, 0f));
            g.drawRect(cutoutX, cutoutY, PIECE_SIZE, PIECE_SIZE);

        } finally {
            g.dispose();
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            ImageIO.write(image, "png", baos);
        } catch (IOException e) {
            throw new RuntimeException("生成验证码图片失败", e);
        }
        return Base64.getEncoder().encodeToString(baos.toByteArray());
    }
}
