package com.sms.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** 固定摘要回归：保证种子账号的 MD5 密码仍能按当前算法登录。 */
class MD5UtilTest {

    @Test
    void seedPasswordHashMatchesDatabaseSeed() {
        // db/student_management.sql 中演示账号密码均为 123456 的摘要。
        assertEquals("e10adc3949ba59abbe56e057f20f883e", MD5Util.md5("123456"));
    }

    @Test
    void md5ReturnsLowercase32HexChars() {
        String hash = MD5Util.md5("student-management-system");
        assertEquals(32, hash.length());
        assertEquals(true, hash.matches("[0-9a-f]{32}"));
    }
}
