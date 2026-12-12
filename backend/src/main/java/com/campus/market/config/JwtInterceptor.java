package com.campus.market.config;

import com.campus.market.common.Result;
import com.campus.market.util.JwtUtil;
import com.campus.market.util.UserContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * JWT 登录校验拦截器:
 * - 白名单: 登录/注册/分类列表/商品浏览 (GET /api/goods, /api/goods/{id})
 * - /api/admin/** 要求管理员角色
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public JwtInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        // CORS 预检直接放行
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        String path = request.getRequestURI();

        if (isAnonymousAllowed(request, path)) {
            return true;
        }

        String token = resolveToken(request);
        if (token == null) {
            return reject(response, 401, "未登录或登录已过期");
        }

        try {
            Claims claims = jwtUtil.parse(token);
            Long userId = Long.valueOf(claims.getSubject());
            String role = claims.get("role", String.class);
            UserContext.set(userId, role);

            if (path.startsWith("/api/admin") && !"admin".equals(role)) {
                return reject(response, 403, "无管理员权限");
            }
            return true;
        } catch (Exception e) {
            return reject(response, 401, "登录凭证无效，请重新登录");
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }

    private boolean isAnonymousAllowed(HttpServletRequest request, String path) {
        if ("/api/auth/login".equals(path) || "/api/auth/register".equals(path)) {
            return true;
        }
        if ("/api/category/list".equals(path)) {
            return true;
        }
        // 商品列表 / 商品详情: 允许未登录浏览
        return HttpMethod.GET.matches(request.getMethod())
                && path.matches("/api/goods(/\\d+)?");
    }

    private String resolveToken(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            return auth.substring(7);
        }
        return null;
    }

    private boolean reject(HttpServletResponse response, int code, String msg) throws Exception {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        response.getOutputStream().write(
                objectMapper.writeValueAsBytes(Result.fail(code, msg)));
        return false;
    }
}
