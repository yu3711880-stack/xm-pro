package com.it.common;

import com.it.entity.Account;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * JWT 工具类：负责签发 Token 和校验解析 Token
 * Token 里只放身份标识（id / username / role / name），不放密码等敏感信息
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expire}")
    private long expire; // 有效期，单位秒

    /** HS256 要求密钥不少于 32 字节 */
    private SecretKey key() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 登录成功后签发 Token
     * <p>
     * 带上 jti（JWT ID，这里用随机 UUID）：它是这个 Token 的唯一编号，
     * 退出登录时把 jti 写进 Redis 黑名单，就能让 Token 提前失效 —— 可撤销的 JWT 靠它实现。
     */
    public String createToken(Account account) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setId(UUID.randomUUID().toString())
                .claim("id", account.getId())
                .claim("username", account.getUsername())
                .claim("role", account.getRole())
                .claim("name", account.getName())
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + expire * 1000))
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 解析并校验 Token
     * 签名不对、格式不对、已过期，统一返回 null
     */
    public Claims parse(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(key())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            return null;
        }
    }
}
