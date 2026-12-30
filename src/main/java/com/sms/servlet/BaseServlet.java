package com.sms.servlet;

import com.google.gson.Gson;
import com.sms.entity.User;
import com.sms.util.Result;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.lang.reflect.Method;

/**
 * 基础 Servlet：通过 method 参数反射分发到具体处理方法，统一 JSON 输出与异常处理。
 * 子类方法签名统一为 public void xxx(HttpServletRequest, HttpServletResponse)。
 */
public class BaseServlet extends HttpServlet {

    private static final Gson GSON = new Gson();

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        // 同源页面不需要预检；如未来确有跨域前端，应由受控反向代理/白名单 CORS 处理。
        // 这里显式结束 OPTIONS，避免其落入反射分发被当成不存在的 index 方法。
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            resp.setHeader("Allow", "GET, POST, OPTIONS");
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
            return;
        }
        String method = req.getParameter("method");
        if (method == null || method.trim().isEmpty()) method = "index";
        try {
            Method m = this.getClass().getMethod(method, HttpServletRequest.class, HttpServletResponse.class);
            m.invoke(this, req, resp);
        } catch (Exception e) {
            Throwable cause = (e.getCause() != null) ? e.getCause() : e;
            writeJson(resp, Result.fail("服务器异常: " + cause.getMessage()));
        }
    }

    // ===== 公共辅助方法 =====

    protected User getLoginUser(HttpServletRequest req) {
        return (User) req.getSession().getAttribute("user");
    }

    protected User requireLogin(HttpServletRequest req) {
        User u = getLoginUser(req);
        if (u == null) throw new RuntimeException("未登录或会话已过期");
        return u;
    }

    protected void requireRole(HttpServletRequest req, String... roles) {
        User u = requireLogin(req);
        for (String r : roles) {
            if (r.equals(u.getRole())) return;
        }
        throw new RuntimeException("无权限执行该操作");
    }

    /** 教师/学生的档案 id（登录时写入 session） */
    protected Long getProfileId(HttpServletRequest req) {
        Object o = req.getSession().getAttribute("profileId");
        return o == null ? null : Long.valueOf(String.valueOf(o));
    }

    protected String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return (v == null || v.trim().isEmpty()) ? null : v.trim();
    }

    /**
     * 通用必填校验：只要有一个参数缺失/全空白就写出统一失败响应并返回 false。
     * 调用方在返回 false 时立即 return，避免重复手写多字段判空。
     */
    protected boolean requireParams(HttpServletRequest req, HttpServletResponse resp, String message, String... names)
            throws IOException {
        for (String name : names) {
            if (param(req, name) == null) {
                writeJson(resp, Result.fail(message));
                return false;
            }
        }
        return true;
    }

    protected Long longParam(HttpServletRequest req, String name) {
        String v = param(req, name);
        if (v == null) return null;
        try {
            return Long.valueOf(v);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    protected Double doubleParam(HttpServletRequest req, String name) {
        String v = param(req, name);
        if (v == null) return null;
        try {
            return Double.valueOf(v);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    protected void writeJson(HttpServletResponse resp, Object obj) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(GSON.toJson(obj));
    }
}
