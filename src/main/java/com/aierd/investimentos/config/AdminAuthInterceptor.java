package com.aierd.investimentos.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

public class AdminAuthInterceptor implements HandlerInterceptor {
    public static final String ADMIN_SESSION_KEY = "ADMIN_ID";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Object adminId = request.getSession().getAttribute(ADMIN_SESSION_KEY);
        if (adminId == null) {
            response.sendRedirect("/admin/login");
            return false;
        }
        return true;
    }
}
