package com.it.common;

import com.it.exception.CustomException;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * 登录失败次数守卫
 * <p>
 * 用 Redis 计数器实现"连续输错 N 次，锁定 M 分钟"：
 * - 计数 key 带角色和账号，避免管理员与员工重名互相影响；
 * - 第一次失败时设置 TTL，之后只做自增，形成固定时间窗口；
 * - 登录成功就删掉计数，之前的失败一笔勾销。
 * 键本身带过期时间，不会像数据库字段那样需要额外清理。
 */
@Component
public class LoginGuard {

    @Resource
    private StringRedisTemplate redis;

    @Value("${login.max-fail:5}")
    private long maxFail;

    @Value("${login.lock-minutes:15}")
    private long lockMinutes;

    /**
     * 计数 key 前统一 trim + 转小写：
     * MySQL 的账号比较默认不区分大小写（utf8mb4_general_ci），
     * 若这里按原样拼 key，"Admin" 和 "admin" 会各记一份，等于送对方一条绕过锁定的路。
     */
    private String key(String role, String username) {
        String normalized = username == null ? "" : username.trim().toLowerCase();
        return RedisKeys.LOGIN_FAIL + role + ":" + normalized;
    }

    public long getLockMinutes() {
        return lockMinutes;
    }

    /**
     * 登录前先看有没有被锁，仍在锁定期就直接拒绝，连密码都不校验
     */
    public void checkLocked(String role, String username) {
        String key = key(role, username);
        String value = redis.opsForValue().get(key);
        if (value == null) {
            return;
        }
        long count;
        try {
            count = Long.parseLong(value);
        } catch (NumberFormatException e) {
            return;
        }
        if (count < maxFail) {
            return;
        }
        Long ttl = redis.getExpire(key, TimeUnit.SECONDS);
        long minutes = (ttl == null || ttl <= 0) ? lockMinutes : (ttl + 59) / 60;
        throw new CustomException("500", "密码错误次数过多，账号已锁定，请 " + minutes + " 分钟后再试");
    }

    /**
     * 记一次失败，返回还剩几次机会（0 表示这次用完了）
     */
    public long onFail(String role, String username) {
        String key = key(role, username);
        Long count = redis.opsForValue().increment(key);
        if (count != null && count == 1L) {
            // 只在第一次失败时设定窗口长度，后续自增不刷新过期时间
            redis.expire(key, Duration.ofMinutes(lockMinutes));
        }
        long used = count == null ? 1 : count;
        return Math.max(0, maxFail - used);
    }

    /**
     * 登录成功，清空失败计数
     */
    public void onSuccess(String role, String username) {
        redis.delete(key(role, username));
    }
}
