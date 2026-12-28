package com.sms.filter;

import com.sms.entity.User;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 登录与角色权限过滤器：保护 /admin、/teacher、/student 下的页面。
 */
@WebFilter(urlPatterns = {"/admin/*", "/teacher/*", "/student/*"})
public class LoginFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // /student/* 与 /teacher/* 同时匹配到 /student、/teacher 两个 Servlet 接口，
        // 接口层由各自 Servlet 校验会话与角色，这里直接放行，避免被按页面规则重定向。
        String servletPath = req.getServletPath();
        if ("/student".equals(servletPath) || "/teacher".equals(servletPath)) {
            chain.doFilter(request, response);
            return;
        }

        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login.html");
            return;
        }

        String uri = req.getRequestURI();
        String role = user.getRole();
        boolean allowed = false;
        if (uri.contains("/admin/") && "ADMIN".equals(role)) allowed = true;
        else if (uri.contains("/teacher/") && "TEACHER".equals(role)) allowed = true;
        else if (uri.contains("/student/") && "STUDENT".equals(role)) allowed = true;

        if (!allowed) {
            resp.sendRedirect(req.getContextPath() + "/login.html");
            return;
        }

        chain.doFilter(request, response);
    }
}
