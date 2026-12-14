package com.springboot2.modules.user.service.info;

import com.baomidou.mybatisplus.spring.service.IService;
import com.springboot2.common.response.PageResponse;
import com.springboot2.modules.user.dto.info.UserInfoPageDTO;
import com.springboot2.modules.user.entity.info.UserInfo;

/**
 * @author hhuabin
 * @date 2026-10-10 11:08
 */
public interface UserInfoService extends IService<UserInfo> {

    /**
     * 按用户名查询用户，供 auth 等其他子域复用。
     *
     * @param userName 用户名
     * @return 用户实体，不存在时返回 null
     */
    UserInfo getUserInfoByUserName(String userName);

    /**
     * 批量查询用户信息（分页），只查 userId 小于等于入参的用户。
     *
     * @param query 分页与过滤条件，可为 null（等价于第 1 页、每页 10 条、不过滤 userId）
     * @return 分页结果，records 为空列表而非 null
     */
    PageResponse<UserInfo> pageUserInfo(UserInfoPageDTO query);
}
