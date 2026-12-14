package com.mall.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mall.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * 统一处理“未登录 401 / 非管理员 403”。冻结。
 * 拦截路径在 WebConfig 中配置；/admin/*.html 静态页面不拦，由 header.js 守卫。
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper;

    public LoginInterceptor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        HttpSession session = request.getSession(false);
        User user = session == null ? null : SessionUtil.getUser(session);
        if (user == null) {
            reject(response, Result.of(401, "未登录", null));
            return false;
        }
        if (request.getRequestURI().startsWith("/admin/") && !Boolean.TRUE.equals(user.getIsAdmin())) {
            reject(response, Result.of(403, "无权限", null));
            return false;
        }
        return true;
    }

    private void reject(HttpServletResponse response, Result<?> result) throws IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
