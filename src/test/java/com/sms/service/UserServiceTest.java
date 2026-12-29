package com.sms.service;

import com.sms.entity.User;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/** 账号响应脱敏回归：管理端列表不得带出密码哈希。 */
class UserServiceTest {

    @Test
    void clearPasswordsRemovesHashesFromEveryAccount() {
        User admin = user("admin", "e10adc3949ba59abbe56e057f20f883e");
        User teacher = user("teacher1", "e10adc3949ba59abbe56e057f20f883e");
        List<User> input = Arrays.asList(admin, teacher);

        List<User> sanitized = UserService.clearPasswords(input);

        assertSame(input, sanitized);
        assertEquals("admin", sanitized.get(0).getUsername());
        assertEquals("teacher1", sanitized.get(1).getUsername());
        assertNull(sanitized.get(0).getPassword());
        assertNull(sanitized.get(1).getPassword());
    }

    private static User user(String username, String hash) {
        User u = new User();
        u.setUsername(username);
        u.setPassword(hash);
        return u;
    }
}
