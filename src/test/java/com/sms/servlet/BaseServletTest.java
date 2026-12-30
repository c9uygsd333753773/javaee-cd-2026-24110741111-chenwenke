package com.sms.servlet;

import org.junit.jupiter.api.Test;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 基类横切能力测试：OPTIONS 预检结束、通用必填校验，不启动容器。 */
class BaseServletTest {

    static class ExposedServlet extends BaseServlet {
        void handle(HttpServletRequest req, HttpServletResponse resp) throws Exception {
            service(req, resp);
        }

        boolean check(HttpServletRequest req, HttpServletResponse resp, String message, String... names) throws Exception {
            return requireParams(req, resp, message, names);
        }
    }

    static class ResponseState {
        int status = 200;
        final Map<String, String> headers = new HashMap<>();
        final StringWriter buffer = new StringWriter();
        final PrintWriter writer = new PrintWriter(buffer);

        String body() {
            writer.flush();
            return buffer.toString();
        }
    }

    private static HttpServletRequest request(String httpMethod, Map<String, String> params) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                BaseServletTest.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getMethod": return httpMethod;
                        case "getParameter": return params.get(String.valueOf(args[0]));
                        case "setCharacterEncoding": return null;
                        default: return defaultValue(method.getReturnType());
                    }
                });
    }

    private static HttpServletResponse response(ResponseState state) {
        return (HttpServletResponse) Proxy.newProxyInstance(
                BaseServletTest.class.getClassLoader(),
                new Class<?>[]{HttpServletResponse.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "setCharacterEncoding": return null;
                        case "setStatus": state.status = (Integer) args[0]; return null;
                        case "setContentType": return null;
                        case "setHeader":
                            state.headers.put(String.valueOf(args[0]), String.valueOf(args[1]));
                            return null;
                        case "getWriter": return state.writer;
                        default: return defaultValue(method.getReturnType());
                    }
                });
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) return null;
        if (type == boolean.class) return false;
        if (type == long.class) return 0L;
        if (type == int.class) return 0;
        return 0;
    }

    @Test
    void optionsReturns204WithAllowHeaderAndNoBody() throws Exception {
        ResponseState state = new ResponseState();
        new ExposedServlet().handle(request("OPTIONS", new HashMap<>()), response(state));
        assertEquals(204, state.status);
        assertEquals("GET, POST, OPTIONS", state.headers.get("Allow"));
        assertEquals("", state.body());
    }

    @Test
    void requireParamsRejectsMissingOrBlankValueWithReadableMessage() throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("username", "admin");
        params.put("password", "   ");
        ResponseState state = new ResponseState();
        boolean ok = new ExposedServlet().check(request("POST", params), response(state), "用户名和密码不能为空", "username", "password");
        assertFalse(ok);
        String json = state.body();
        assertTrue(json.contains("\"code\":1"));
        assertTrue(json.contains("用户名和密码不能为空"));
    }

    @Test
    void requireParamsAcceptsAllPresentWithoutWritingResponse() throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("username", "admin");
        params.put("password", "secret");
        ResponseState state = new ResponseState();
        boolean ok = new ExposedServlet().check(request("POST", params), response(state), "用户名和密码不能为空", "username", "password");
        assertTrue(ok);
        assertEquals("", state.body());
    }
}
