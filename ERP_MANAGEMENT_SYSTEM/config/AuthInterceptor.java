package com.example.ERP_MANAGEMENT_SYSTEM.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }
        Object userId = request.getSession(false) == null
                ? null : request.getSession(false).getAttribute("userId");
        if (userId == null) {
            writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "Authentication required.");
            return false;
        }

        boolean modifying = !"GET".equals(request.getMethod());
        String role = (String) request.getSession(false).getAttribute("role");
        if (modifying && !"ADMIN".equals(role)) {
            writeError(response, HttpServletResponse.SC_FORBIDDEN,
                    "Administrator access is required for this action.");
            return false;
        }
        return true;
    }

    private void writeError(HttpServletResponse response, int status, String message)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"status\":" + status + ",\"message\":\"" + message + "\"}");
    }
}
