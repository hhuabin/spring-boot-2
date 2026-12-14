package com.springboot2.modules.user.service.info.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.springboot2.common.response.PageResponse;
import com.springboot2.modules.user.dto.info.UserInfoPageDTO;
import com.springboot2.modules.user.entity.info.UserInfo;
import com.springboot2.modules.user.mapper.info.UserInfoMapper;
import com.springboot2.modules.user.service.info.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author hhuabin
 * @date 2026-10-10 11:09
 */
@Service
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo> implements UserInfoService {

    @Autowired
    UserInfoMapper userInfoMapper;

    /** 默认页码 */
    private static final int DEFAULT_PAGE_NUM = 1;

    /** 默认每页显示条数 */
    private static final int DEFAULT_PAGE_SIZE = 10;

    /**
     * 通过用户名查询用户信息
     * @param userName 用户名
     * @return
     */
    @Override
    public UserInfo getUserInfoByUserName(String userName) {
        LambdaQueryWrapper<UserInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserInfo::getUserName, userName);

        return userInfoMapper.selectOne(wrapper);
    }

    /**
     * 分页查询小于等于给定 userId 的用户信息
     * @param query 分页与过滤条件，可为 null（等价于第 1 页、每页 10 条、不过滤 userId）
     * @return
     */
    @Override
    public PageResponse<UserInfo> pageUserInfo(UserInfoPageDTO query) {
        UserInfoPageDTO condition = query == null ? new UserInfoPageDTO() : query;

        int pageNum = condition.getPageNum() == null || condition.getPageNum() < 1
                ? DEFAULT_PAGE_NUM : condition.getPageNum();
        int pageSize = condition.getPageSize() == null || condition.getPageSize() < 1
                ? DEFAULT_PAGE_SIZE : condition.getPageSize();
        // 防止前端传值过大，拖垮数据库
        pageSize = Math.min(pageSize, 500);

        LambdaQueryWrapper<UserInfo> wrapper = new LambdaQueryWrapper<>();
        // userId 不传时不拼该条件
        wrapper.le(condition.getUserId() != null, UserInfo::getUserId, condition.getUserId())
                // 主键倒序，保证分页顺序稳定
                .orderByAsc(UserInfo::getUserId);

        // 分页插件（PaginationInnerInterceptor）会自动拼接 count 与 limit
        IPage<UserInfo> page = this.page(new Page<>(pageNum, pageSize), wrapper);

        return new PageResponse<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

}
