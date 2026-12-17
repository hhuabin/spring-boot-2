package com.springboot2.common.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.springboot2.common.annotation.IgnoreAuth;
import com.springboot2.common.enums.ResultCode;
import com.springboot2.common.response.BaseResponse;
import com.springboot2.utils.jwt.JwtUtil;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @description 登录校验拦截器。每个请求进来先验票，票不对就按业务码返回
 * 对应的 BaseResponse 并拦下请求，HTTP 状态保持 200，由前端按 body 里的 code 判断。
 * <p>
 * 校验顺序：跨域预检放行 -> {@code @IgnoreAuth} 放行 -> 取 token -> 验票。
 * token 失效会区分「缺失 / 过期 / 无效」三种，返回不同业务码。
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
     * @param request 请求对象
     * @param response 响应对象
     * @param handler handler 方法
     * @return 返回 true 放行，false 拦截
     * @throws Exception
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 跨域预检请求不带 token，直接放行
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        // 类或方法上标注了 @IgnoreAuth，跳过登录校验
        if (hasIgnoreAuth(handler)) {
            return true;
        }

        // 从请求头 Authorization 里抠出 token
        String header = request.getHeader("Authorization");
        String token = header != null && header.startsWith(PREFIX)
                ? header.substring(PREFIX.length())
                : null;

        if (!StringUtils.hasText(token)) {
            log.warn("拦截请求（token 缺失） | URI={}", request.getRequestURI());
            return unauthorized(response, ResultCode.TOKEN_MISSING);
        }

        try {
            // 验票通过，把 userId 放进 request，Controller 里可以直接取
            request.setAttribute("userId", jwtUtil.getUserId(token));
            return true;
        } catch (ExpiredJwtException e) {
            // token 已过期，和「无效」分开，前端好区分是否要引导重新登录
            log.warn("拦截请求（token 过期） | URI={} | token={}", request.getRequestURI(), token);
            return unauthorized(response, ResultCode.TOKEN_EXPIRED);
        } catch (JwtException | IllegalArgumentException e) {
            // 签名被改、格式乱等，统一记为无效凭证
            log.warn("拦截请求（token 无效） | URI={} | token={}", request.getRequestURI(), token);
            return unauthorized(response, ResultCode.TOKEN_INVALID);
        }
    }

    /**
     * 判断当前请求对应的处理方法（或其所在的类）上有没有标 @IgnoreAuth。
     * 有的话就跳过登录校验，没有则走正常 token 校验。
     *
     * @param handler 当前请求匹配到的处理器。正常请求都是 HandlerMethod
     *                （即 Controller 里的某个方法）；但静态资源、错误页等
     *                不是方法调用，handler 就不是 HandlerMethod。
     * @return true 表示需要免登录放行，false 表示仍需校验 token
     */
    private boolean hasIgnoreAuth(Object handler) {
        // 非方法类处理器（如静态资源、404 页）没有"类"和"方法"概念，
        // 自然也不会有注解，直接按"需要校验"处理
        if (!(handler instanceof HandlerMethod)) {
            return false;
        }

        // 强转成 HandlerMethod，才能拿到"当前执行的是哪个方法"以及"它属于哪个类"
        HandlerMethod handlerMethod = (HandlerMethod) handler;

        // 方法上标了 @IgnoreAuth -> 免登录
        boolean methodHasAnnotation = handlerMethod.hasMethodAnnotation(IgnoreAuth.class);
        // 类上标了 @IgnoreAuth -> 整个 Controller 所有接口都免登录
        boolean classHasAnnotation = handlerMethod.getBeanType().isAnnotationPresent(IgnoreAuth.class);

        // 只要方法或类任一命中，就放行
        return methodHasAnnotation || classHasAnnotation;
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
    private boolean unauthorized(HttpServletResponse response, ResultCode resultCode, String message) throws IOException {

        BaseResponse<Void> body = new BaseResponse<>(resultCode.getCode(), message);

        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(body));
        return false;
    }

    /**
     * 整体处理完毕
     * @param request
     * @param response
     * @param handler
     * @param ex 如果 handler 报错就是异常对象
     * @throws Exception
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {}
}
