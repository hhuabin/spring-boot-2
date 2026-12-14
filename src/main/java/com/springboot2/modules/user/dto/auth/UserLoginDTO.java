package com.springboot2.modules.user.dto.auth;

import com.springboot2.common.request.BaseRequest;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 用户登录请求参数。
 */
@Getter
@Setter
@ToString
public class UserLoginDTO extends BaseRequest {

    private String userName;

    private String password;
}
