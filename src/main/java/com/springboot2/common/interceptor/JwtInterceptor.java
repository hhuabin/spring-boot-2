package com.springboot2.common.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.springboot2.common.enums.ResultCode;
import com.springboot2.common.response.BaseResponse;
import com.springboot2.utils.jwt.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @description 登录校验拦截器。每个请求进来先验票，票不对就返回
 * code=401 的 BaseResponse 并拦下请求，HTTP 状态保持 200。
 * @author hhuabin
 * @date 2026-11-11 11:25
 */
@Slf4j
@Component
public class JwtInterceptor implements HandlerInterceptor {

    /**
     * 前端请求头里 token 的前缀，格式：Authorization: Bearer xxxxx
     */
    private static final String PREFIX = "Bearer ";

    @Resource
    private JwtUtil jwtUtil;

    @Resource
    private ObjectMapper objectMapper;

    /**
     * 请求预处理
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 跨域预检请求不带 token，直接放行
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        // 从请求头 Authorization 里抠出 token
        String header = request.getHeader("Authorization");
        String token = header != null && header.startsWith(PREFIX)
                ? header.substring(PREFIX.length())
                : null;

        if (!StringUtils.hasText(token)) {
            return unauthorized(response, ResultCode.UNAUTHORIZED);
        }

        try {
            // 验票通过，把 userId 放进 request，Controller 里可以直接取
            request.setAttribute("userId", jwtUtil.getUserId(token));
            return true;
        } catch (Exception e) {
            log.warn("token 校验失败：{}", e.getMessage());
            return unauthorized(response, ResultCode.UNAUTHORIZED, "登录已过期或无效，请重新登录");
        }
    }

    /**
     * 用枚举默认文案返回 401
     */
    private boolean unauthorized(HttpServletResponse response, ResultCode resultCode) throws IOException {
        return unauthorized(response, resultCode, resultCode.getMessage());
    }

    /**
     * 用指定文案返回 401。
     * HTTP 状态码不动，仍是 200，让前端统一按 body 里的 code 判断。
     *
     * @return 固定返回 false，表示拦下这次请求
     */
    private boolean unauthorized(HttpServletResponse response, ResultCode resultCode, String message)
            throws IOException {
        BaseResponse<Void> body = new BaseResponse<>(resultCode.getCode(), message);

        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(body));
        return false;
    }

    /** 请求处理完成之后 */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {}
}
