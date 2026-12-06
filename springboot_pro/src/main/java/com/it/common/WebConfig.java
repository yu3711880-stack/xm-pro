package com.it.common;

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 注册鉴权拦截器
 * <p>
 * 放行的接口：
 * - /login /register：登录注册本身不需要 Token
 * - /captcha：登录页要先拿到验证码，此时还没有 Token
 * - /files/download/**：图片是用 <img src> 直接加载的，浏览器没法带请求头，所以文件下载保持公开
 * - /error：异常转发路径
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Resource
    private AuthInterceptor authInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/login", "/register", "/captcha", "/error", "/files/download/**");
    }
}
