package com.it.common;

import cn.hutool.core.util.StrUtil;
import io.jsonwebtoken.Claims;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Date;

/**
 * Token 黑名单服务
 * <p>
 * JWT 天生是无状态的：签发出去就收不回来，用户点"退出登录"只是前端删了本地缓存，
 * 那个 Token 在有效期内依然能通过拦截器 —— 这是 JWT 最大的短板。
 * 这里用 Redis 补上"可撤销"：退出时把 Token 的唯一编号（jti）写进黑名单，
 * TTL 设成 Token 的剩余有效期，过期后 Redis 自动删除，不会无限增长。
 */
@Component
public class TokenService {

    private static final Logger log = LoggerFactory.getLogger(TokenService.class);

    @Resource
    private StringRedisTemplate redis;

    @Resource
    private JwtUtil jwtUtil;

    /**
     * 把 Token 拉黑（退出登录时调用）
     */
    public void revoke(String token) {
        Claims claims = jwtUtil.parse(token);
        if (claims == null) {
            return; // 签名不对或已过期，本来就用不了，不用记
        }
        String jti = claims.getId();
        Date expiration = claims.getExpiration();
        if (StrUtil.isBlank(jti) || expiration == null) {
            return; // 老版本 Token 没有 jti，没法拉黑，等它自然过期
        }
        long ttl = expiration.getTime() - System.currentTimeMillis();
        if (ttl <= 0) {
            return;
        }
        redis.opsForValue().set(RedisKeys.TOKEN_BLACK + jti, "1", Duration.ofMillis(ttl));
    }

    /**
     * 判断 Token 是否已被拉黑
     * <p>
     * Redis 挂了的时候放行而不是拒绝：黑名单只影响"已经退出的 Token"，
     * 让整个系统不可用代价太大，所以这里 fail-open，并打日志提醒去看 Redis。
     */
    public boolean isRevoked(String jti) {
        if (StrUtil.isBlank(jti)) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(redis.hasKey(RedisKeys.TOKEN_BLACK + jti));
        } catch (Exception e) {
            log.warn("Redis 不可用，跳过 Token 黑名单校验：{}", e.getMessage());
            return false;
        }
    }
}
