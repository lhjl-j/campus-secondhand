package com.example.campussecondhand.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private final JwtUtil jwtUtil = new JwtUtil();

    @Test
    void 生成的令牌校验通过且可解析用户名与角色() {
        String token = jwtUtil.generateToken("admin", 1);

        assertTrue(jwtUtil.validateToken(token));
        assertEquals("admin", jwtUtil.getUsernameFromToken(token));
        assertEquals(1, jwtUtil.getRoleFromToken(token));
    }

    @Test
    void 普通用户令牌角色为零() {
        String token = jwtUtil.generateToken("stu", 0);

        assertTrue(jwtUtil.validateToken(token));
        assertEquals("stu", jwtUtil.getUsernameFromToken(token));
        assertEquals(0, jwtUtil.getRoleFromToken(token));
    }

    @Test
    void 随机非法令牌校验失败且解析返回空() {
        assertFalse(jwtUtil.validateToken("not-a-valid-token"));
        assertNull(jwtUtil.getUsernameFromToken("not-a-valid-token"));
        assertEquals(0, jwtUtil.getRoleFromToken("not-a-valid-token"));
    }

    @Test
    void 篡改签名后的令牌校验失败() {
        String token = jwtUtil.generateToken("admin", 1);
        String tampered = token.substring(0, token.length() - 4) + "xxxx";

        assertFalse(jwtUtil.validateToken(tampered));
    }
}
