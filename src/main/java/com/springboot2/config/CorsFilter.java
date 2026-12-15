package com.springboot2.config;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 全局跨域过滤器（临时方案）。
 * 绕过 Spring 的 CORS 处理，直接给所有响应塞上 Access-Control-Allow-Origin: *，
 * 彻底放开同源策略校验。
 *
 * <p><b>注意：此方案等于关闭了浏览器的同源保护，存在安全风险，仅限开发联调临时使用。</b>
 * 上线前必须删除本类，改为在 nginx 网关层配置跨域。
 *
 * @author hhuabin
 * @date 2026-12-15
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorsFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // 允许所有来源
        resp.setHeader("Access-Control-Allow-Origin", "*");
        // 允许所有请求头
        resp.setHeader("Access-Control-Allow-Headers", "*");
        // 允许所有请求方法
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, PATCH, OPTIONS");
        // 预检结果缓存 1 小时，减少 OPTIONS 请求
        resp.setHeader("Access-Control-Max-Age", "3600");

        // OPTIONS 预检请求直接返回 200，不再往下走，避免进拦截器验 token
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            resp.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        chain.doFilter(request, response);
    }
}
