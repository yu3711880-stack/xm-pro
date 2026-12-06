package com.it.controller;

import cn.hutool.core.util.StrUtil;
import com.it.common.CaptchaService;
import com.it.common.Result;
import com.it.common.TokenService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * 认证相关接口：验证码、退出登录
 * <p>
 * /login 保留在 HelloController 里，这里只放"登录之外"的两个：
 * - GET  /captcha：登录前要能拿，所以在 WebConfig 里放行（不需要 Token）
 * - POST /logout ：需要携带 Token，把当前 Token 拉黑，服务端立即失效
 */
@RestController
public class AuthController {

    @Resource
    private CaptchaService captchaService;

    @Resource
    private TokenService tokenService;

    /**
     * 获取图形验证码：返回 uuid 和图片 base64
     */
    @GetMapping("/captcha")
    public Result captcha() {
        return Result.success(captchaService.generate());
    }

    /**
     * 退出登录：把当前 Token 写进 Redis 黑名单，之后再用它请求一律 401
     */
    @PostMapping("/logout")
    public Result logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        if (StrUtil.isNotBlank(authorization) && authorization.startsWith("Bearer ")) {
            tokenService.revoke(authorization.substring(7));
        }
        return Result.success();
    }
}
