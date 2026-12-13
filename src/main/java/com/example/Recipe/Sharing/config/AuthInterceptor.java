package com.example.Recipe.Sharing.config;

import java.io.IOException;

import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class AuthInterceptor implements HandlerInterceptor {

    private final String requiredRole;

    public AuthInterceptor(String requiredRole) {
        this.requiredRole = requiredRole;
    }

    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
            Object handler) throws IOException {

        HttpSession session = request.getSession(false);
        String role = (session == null) ? null : (String) session.getAttribute("role");
        String base = request.getContextPath();

        if (role == null) {
            response.sendRedirect(base + ("admin".equals(requiredRole) ? "/LoginAdmin" : "/LoginUser"));
            return false;
        }

        if (requiredRole != null && !requiredRole.equals(role)) {
            response.sendRedirect(base + ("admin".equals(role) ? "/dashboardAdmin" : "/dashboardUser"));
            return false;
        }

        return true;
    }

}
