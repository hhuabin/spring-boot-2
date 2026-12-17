package com.springboot2.common.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * 接口请求 / 响应日志切面。
 * <p>
 * 通过 AOP 环绕通知，在 Controller 方法执行前后记录入参和返回值，
 * 以及整个方法的耗时。相比 Filter 包装流的做法，这里拿到的是
 * 反序列化后的参数对象和返回对象，打印出来更直观，代码也更简单。
 *
 * @author hhuabin
 * @date 2026-12-17
 */
@Slf4j
@Aspect
@Component
public class ApiLogAspect {

    /**
     * 切点：切 com.springboot2.modules 下所有 controller 包里的方法。
     * 用 .. 通配任意层级的包路径，新增模块无需改动这里。
     */
    @Around("execution(* com.springboot2.modules..controller..*(..))")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {

        long start = System.currentTimeMillis();

        // 请求方式 + URL
        String httpInfo = getHttpInfo();

        // 当前登录用户 id（由 JwtInterceptor 验票后注入到 request）
        Object userId = getUserId();

        // 入参（过滤掉 Servlet 对象和上传文件，避免打印流）
        String args = getArgs(joinPoint);

        log.info(">>> 请求 | {} | userId={} | 入参={}", httpInfo, userId, args);

        Object result = null;
        try {
            result = joinPoint.proceed();
            return result;
        } finally {
            long cost = System.currentTimeMillis() - start;
            log.info("<<< 响应 | 耗时={}ms | 返回值={}", cost, result);
        }
    }

    /**
     * 拿到当前请求的方法和 URL，如 POST /user/infos/userInfoById。
     * 拿不到（非 Web 请求）时返回空串。
     */
    private String getHttpInfo() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return "";
        }
        HttpServletRequest request = attrs.getRequest();
        return request.getMethod() + " " + request.getRequestURI();
    }

    /**
     * 拿到当前登录用户 id。它是 JwtInterceptor 验票通过后
     * 通过 request.setAttribute("userId", ...) 塞进去的，
     * 这里从 request 里取出来记录。
     * 拿不到（如 @IgnoreAuth 放行的接口）时返回 null。
     */
    private Object getUserId() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return null;
        }
        return attrs.getRequest().getAttribute("userId");
    }

    /**
     * 把方法入参拼成字符串。过滤掉 HttpServletRequest / HttpServletResponse /
     * MultipartFile 这些没法或不该序列化的对象。
     */
    private String getArgs(ProceedingJoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0) {
            return "";
        }

        return Arrays.stream(args)
                .filter(arg -> !(arg instanceof HttpServletRequest)
                        && !(arg instanceof HttpServletResponse)
                        && !(arg instanceof MultipartFile))
                .map(Object::toString)
                .collect(Collectors.joining(", "));
    }
}
