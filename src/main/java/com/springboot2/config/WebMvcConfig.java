package com.springboot2.config;

import com.springboot2.common.interceptor.JwtInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

/**
 * @author hhuabin
 * @description Web 相关配置：注册 JWT 拦截器并声明免登录白名单
 * @date 2026-11-11 11:28
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    // 自定义 jwt 登录拦截器
    @Resource
    private JwtInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                // 默认所有接口都需要登录
                .addPathPatterns("/**")
                // 白名单：登录接口、测试接口、错误页
                .excludePathPatterns(
                        "/user/auths/login",
                        "/test/**",
                        "/error"
                );
    }
}
