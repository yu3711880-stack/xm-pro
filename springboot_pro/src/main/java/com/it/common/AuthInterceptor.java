package com.it.common;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import io.jsonwebtoken.Claims;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * 登录鉴权 + 角色权限拦截器
 * <p>
 * 1. 从请求头 Authorization: Bearer xxx 中取出 Token 并校验，校验不过返回 401；
 * 2. 校验通过后把身份信息写进 request attribute，供 Controller 使用；
 * 3. 管理员专属接口（ADMIN）被普通员工（EMP）访问时返回 403，防止越权；
 * 4. 员工专属接口（EMP，如 /myArticle 投稿）被管理员访问时同样返回 403：
 *    管理员只有审核权，不能自己写文章、也不能借员工通道改稿删稿。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Resource
    private JwtUtil jwtUtil;

    @Resource
    private TokenService tokenService;

    /** 仅 ADMIN 可访问的接口前缀 */
    private static final List<String> ADMIN_ONLY = Arrays.asList(
            "/admin", "/employee", "/department", "/article"
    );

    /** 仅员工可访问的接口前缀（投稿通道）；注意员工 Token 里的角色值是 EMP */
    private static final List<String> EMPLOYEE_ONLY = Arrays.asList(
            "/myArticle"
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        // 跨域预检请求直接放过，交给 CorsFilter 处理
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("Authorization");
        if (StrUtil.isNotBlank(token) && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        Claims claims = StrUtil.isBlank(token) ? null : jwtUtil.parse(token);
        if (claims == null) {
            return reject(response, 401, "登录已失效，请重新登录");
        }

        // 黑名单校验：已经点过退出登录的 Token，即使签名和有效期都正常也不能再用
        if (tokenService.isRevoked(claims.getId())) {
            return reject(response, 401, "登录已失效，请重新登录");
        }

        Object idValue = claims.get("id");
        String role = claims.get("role", String.class);
        if (idValue == null || StrUtil.isBlank(role)) {
            return reject(response, 401, "登录已失效，请重新登录");
        }
        Integer authId = Integer.valueOf(String.valueOf(idValue));

        // 角色校验：防止普通员工访问管理员接口
        String path = request.getRequestURI();
        if (!"ADMIN".equals(role)) {
            for (String prefix : ADMIN_ONLY) {
                if (path.startsWith(prefix)) {
                    return reject(response, 403, "没有权限访问该功能");
                }
            }
        }
        // 反向校验：管理员不能走员工投稿通道（管理员只审核，不写文章）
        if (!"EMP".equals(role)) {
            for (String prefix : EMPLOYEE_ONLY) {
                if (path.startsWith(prefix)) {
                    return reject(response, 403, "管理员不能投稿，只能审核");
                }
            }
        }

        // 把当前登录人交给后面的 Controller，业务代码不要再相信前端传来的 id / role
        request.setAttribute("authId", authId);
        request.setAttribute("authRole", role);
        // 姓名只用于展示（比如投稿时记作者名），不影响权限判断
        request.setAttribute("authName", claims.get("name", String.class));
        return true;
    }

    private boolean reject(HttpServletResponse response, int status, String msg) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JSONUtil.toJsonStr(Result.error(String.valueOf(status), msg)));
        return false;
    }
}
