package com.it.common;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;

/**
 * 跨域配置
 * <p>
 * 原来是对所有来源放开 "*"，任何网站都能拿着用户的 Token 调我们的接口。
 * 现在改成只放行 application.yml 里 cors.allowed-origins 列出的来源。
 */
@Configuration
public class CorsConfig {

    /** 多个来源用逗号分隔；默认值覆盖 vite dev(5173) 和后端自身的 9090 */
    @Value("${cors.allowed-origins:http://localhost:5173,http://127.0.0.1:5173,http://localhost:9090}")
    private String allowedOrigins;

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration corsConfiguration = new CorsConfiguration();

        // 1 逐个白名单来源（支持 http://localhost:* 这种带端口的通配写法）
        Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .forEach(corsConfiguration::addAllowedOriginPattern);

        // 2 只放行前端真正会用到的请求头，不再 "*"
        corsConfiguration.addAllowedHeader("Authorization");
        corsConfiguration.addAllowedHeader("Content-Type");
        corsConfiguration.addAllowedHeader("X-Requested-With");

        // 3 只放行实际用到的请求方法
        corsConfiguration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        // 4 允许携带凭证（Cookie / Authorization）。
        // 注意：开启后来源就不能写 "*"，必须逐个登记，否则浏览器会直接拒绝响应
        corsConfiguration.setAllowCredentials(true);

        // 5 预检结果缓存 1 小时，减少 OPTIONS 往返
        corsConfiguration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfiguration);
        return new CorsFilter(source);
    }
}
