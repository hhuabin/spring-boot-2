package com.springboot2.modules.user.dto.info;

import com.springboot2.common.request.BaseRequest;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @description 用户信息分页查询请求参数
 * @author hhuabin
 * @date 2026-12-14 10:10
 */
@Getter
@Setter
@ToString
public class UserInfoPageDTO extends BaseRequest {

    /** 页码，从 1 开始，默认 1 */
    private Integer pageNum = 1;

    /** 每页条数，默认 10，最大 100 */
    private Integer pageSize = 10;

    /** 用户 id，查询小于等于该 userId 的用户信息 */
    private Long userId;

}
