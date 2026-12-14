package com.springboot2.modules.user.service.auth.impl;

import com.springboot2.modules.user.dto.auth.UserLoginDTO;
import com.springboot2.modules.user.service.auth.UserAuthService;
import com.springboot2.modules.user.vo.auth.LoginVO;
import com.springboot2.modules.user.entity.info.UserInfo;
import com.springboot2.modules.user.service.info.UserInfoService;
import com.springboot2.modules.user.vo.info.UserInfoVO;
import com.springboot2.utils.jwt.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @description 用户认证服务实现。跨子域取数只走 UserInfoService 接口，
 * 不直接触碰 info 子域的 mapper / entity 之外的内部类。
 * @author hhuabin
 * @date 2026-11-02 16:21
 */
@Slf4j
@Service
public class UserAuthServiceImpl implements UserAuthService {

    @Resource
    private UserInfoService userInfoService;

    @Resource
    private JwtUtil jwtUtil;

    @Override
    public LoginVO getAccessTokenByUserName(UserLoginDTO request) {
        UserInfo userInfo = userInfoService.getUserInfoByUserName(request.getUserName());

        // 用户不存在和密码不正确使用相同提示，避免泄露用户名是否存在。
        if (userInfo == null || !Objects.equals(userInfo.getPassword(), request.getPassword())) {
            return null;
        }

        LoginVO loginVO = new LoginVO();
        // 签发 token：把 userId 放进票里，返回给前端
        loginVO.setAccessToken(jwtUtil.generateToken(userInfo.getUserId()));
        loginVO.setUserInfo(UserInfoVO.from(userInfo));
        return loginVO;
    }
}
