package com.sms.util;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** 固化统一响应契约，特别是容易误用的 ok(Object) 重载。 */
class ResultTest {

    @Test
    void okWithObjectPutsPayloadInData() {
        Result r = Result.ok("新增成功");
        // 单字符串参数绑定到 ok(Object data)，而不是 ok(String msg,Object data)。
        assertEquals(0, r.getCode());
        assertEquals("操作成功", r.getMsg());
        assertEquals("新增成功", r.getData());
    }

    @Test
    void okWithMessageAndDataSetsBoth() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("role", "ADMIN");
        Result r = Result.ok("登录成功", data);
        assertEquals(0, r.getCode());
        assertEquals("登录成功", r.getMsg());
        assertEquals(data, r.getData());
    }

    @Test
    void failUsesCodeOneAndNullData() {
        Result r = Result.fail("成绩必须在 0-100 之间");
        assertEquals(1, r.getCode());
        assertEquals("成绩必须在 0-100 之间", r.getMsg());
        assertNull(r.getData());
    }
}
