package com.gdou.suyuan1.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

public class AuthInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        if (uri.startsWith("/api/auth/") ||
                uri.startsWith("/v3/api-docs/") ||
                uri.startsWith("/swagger-ui/") ||
                uri.equals("/swagger-ui.html") ||
                uri.startsWith("/api/trace") ||
                uri.startsWith("/api/qr/") ||
                uri.startsWith("/actuator") ||
                uri.equals("/health")
        ) {
            return true;
        }
        HttpSession session = request.getSession(false);
        if (session != null) {
            // 企业端登录
            if (session.getAttribute("LOGIN_NODE") != null) {
                return true;
            }
            // 管理端访问：允许 /api/admin/**、/api/stats/** 和 /api/batch/unified/admin/** 路径，需要 ADMIN_LOGIN 已登录
            if ((uri.startsWith("/api/admin/") || uri.startsWith("/api/stats/") || uri.startsWith("/api/batch/unified/admin/")) && session.getAttribute("ADMIN_LOGIN") != null) {
                return true;
            }
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        return false;
    }
}

