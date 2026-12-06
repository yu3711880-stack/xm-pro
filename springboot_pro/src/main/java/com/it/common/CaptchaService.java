package com.it.common;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 图形验证码服务
 * <p>
 * 图片本身不存服务器：验证码文本按 uuid 存 Redis（5 分钟过期），
 * 图片以 base64 直接回给前端，前后端都不用落地文件。
 * 校验是一次性的：不管输对输错都删掉，防止同一个码被反复尝试。
 */
@Component
public class CaptchaService {

    @Resource
    private StringRedisTemplate redis;

    @Value("${login.captcha-expire:5}")
    private long expireMinutes;

    /**
     * 生成一张 4 位字符的干扰线验证码
     */
    public Map<String, String> generate() {
        LineCaptcha captcha = CaptchaUtil.createLineCaptcha(120, 40, 4, 10);
        String uuid = UUID.randomUUID().toString().replace("-", "");
        redis.opsForValue().set(
                RedisKeys.CAPTCHA + uuid,
                captcha.getCode(),
                Duration.ofMinutes(expireMinutes)
        );

        Map<String, String> map = new LinkedHashMap<>();
        map.put("uuid", uuid);
        map.put("img", captcha.getImageBase64Data()); // 已带 data:image/png;base64, 前缀
        return map;
    }

    /**
     * 校验并立即作废
     */
    public boolean verify(String uuid, String code) {
        if (StrUtil.hasBlank(uuid, code)) {
            return false;
        }
        String key = RedisKeys.CAPTCHA + uuid;
        String expected = redis.opsForValue().get(key);
        redis.delete(key); // 一次性，先删再判
        return expected != null && expected.equalsIgnoreCase(code.trim());
    }
}
