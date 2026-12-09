package com.springboot2.utils.jwt;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * @author hhuabin
 * @description JwtUtil 单元测试：发票、读票、查过期
 * @date 2026-11-11 11:35
 */
@Slf4j
class JwtUtilTest {

    private static final String SECRET = "spring-boot-2-jwt-secret-key-change-me-in-prod-2026";

    private final JwtUtil jwtUtil = new JwtUtil(SECRET, 7200);

    @Test
    void generateTokenShouldReturnUserId() {
        String token = jwtUtil.generateToken(1000001L);
        log.info("token:{}", token);
        Assertions.assertEquals(1000001L, jwtUtil.getUserId(token));
    }

    @Test
    void freshTokenShouldNotBeExpired() {
        String token = jwtUtil.generateToken(1000001L);
        log.info("isExpired:{}", jwtUtil.isExpired(token));
        Assertions.assertFalse(jwtUtil.isExpired(token));
    }

    @Test
    void expiredTokenShouldBeDetected() {
        // 有效期给 -1 秒，生成的票一出来就已经过期
        JwtUtil expiredJwtUtil = new JwtUtil(SECRET, -1L);
        String token = expiredJwtUtil.generateToken(1000001L);
        log.info("isExpired:{}", jwtUtil.isExpired(token));
        Assertions.assertTrue(jwtUtil.isExpired(token));
    }

    @Test
    void tamperedTokenShouldFail() {
        String token = jwtUtil.generateToken(1000001L);
        // 改动最后一个字符，签名就对不上了
        String tampered = token.substring(0, token.length() - 1)
                + (token.endsWith("A") ? "B" : "A");

        Assertions.assertThrows(Exception.class, () -> jwtUtil.getUserId(tampered));
        // 解析不了的票，方法 3 也认为不能用
        Assertions.assertTrue(jwtUtil.isExpired(tampered));
    }
}
