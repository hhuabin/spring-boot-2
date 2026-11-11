package com.springboot2.modules.user.service.info;

import com.springboot2.modules.user.entity.info.UserInfo;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @author hhuabin
 * @description
 * @date 2026-11-11 10:37
 */
@Slf4j
@SpringBootTest
public class UserInfoServiceTest {

    @Autowired
    UserInfoService userInfoService;

    @Test
    void getUserInfoByUserNameTest() {
        UserInfo userInfo = userInfoService.getUserInfoByUserName("bin");

        log.info("查询结果：{}", userInfo);
        Assertions.assertNotNull(userInfo, "用户名 bin 未查询到用户");
    }

    /**
     * 按主键查询：对应 UserInfoController#getUserInfoById 所调用的 getById
     */
    @Test
    void getUserInfoByIdTest() {
        UserInfo userInfo = userInfoService.getById(1000001L);

        log.info("按 id 查询结果：{}", userInfo);
        Assertions.assertNotNull(userInfo, "user_id=1000001 未查询到用户");
        Assertions.assertEquals(1000001L, userInfo.getUserId());
        Assertions.assertEquals("bin", userInfo.getUserName());
    }

    /**
     * 按主键查不到时应返回 null，Controller 依赖该 null 转成 USER_NOT_FOUND
     */
    @Test
    void getUserInfoByIdNotFoundTest() {
        UserInfo userInfo = userInfoService.getById(-1L);

        log.info("不存在的 id 查询结果：{}", userInfo);
        Assertions.assertNull(userInfo, "不存在的 id 不应查到用户");
    }
}
