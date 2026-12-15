package com.springboot2.common.exception;

import com.springboot2.common.enums.ResultCode;
import com.springboot2.common.response.BaseResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

/**
 * @description 全局异常拦截器。兜住所有 Controller 抛出的异常
 * 统一转成 BaseResponse，HTTP 状态保持 200，由前端按 body 里的 code 判断
 * @author hhuabin
 * @date 2026-12-15 15:41
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常：Service 层主动抛出，直接透传其状态码和文案
     */
    @ExceptionHandler(BusinessException.class)
    public BaseResponse<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常：code={}, message={}", e.getCode(), e.getMessage());
        return new BaseResponse<>(e.getCode(), e.getMessage());
    }

    /**
     * 参数校验异常（@Valid / @Validated 在 @RequestBody 上失效时）
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public BaseResponse<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {

        String message = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(FieldError::getDefaultMessage)
                .orElse(ResultCode.PARAM_ERROR.getMessage());

        log.warn("参数校验失败：{}", message);
        return new BaseResponse<>(ResultCode.PARAM_ERROR.getCode(), message);
    }

    /**
     * 表单参数 / @ModelAttribute 参数绑定及校验异常
     */
    @ExceptionHandler(BindException.class)
    public BaseResponse<Void> handleBindException(BindException e) {

        String message = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(FieldError::getDefaultMessage)
                .orElse(ResultCode.PARAM_ERROR.getMessage());

        log.warn("参数绑定失败：{}", message);
        return new BaseResponse<>(ResultCode.PARAM_ERROR.getCode(), message);
    }

    /**
     * 缺少必填请求参数
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public BaseResponse<Void> handleMissingParameter(MissingServletRequestParameterException e) {

        String message = "缺少必填参数：" + e.getParameterName();

        log.warn(message);
        return new BaseResponse<>(ResultCode.PARAM_ERROR.getCode(), message);
    }

    /**
     * 请求体缺失或 JSON 格式错误。
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public BaseResponse<Void> handleMessageNotReadable(HttpMessageNotReadableException e) {

        log.warn("请求体解析失败：{}", e.getMessage());

        return new BaseResponse<>(ResultCode.PARAM_ERROR.getCode(), "请求体格式错误");
    }

    /**
     * 请求方式不支持（GET/POST 用错）
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public BaseResponse<Void> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {

        log.warn("请求方式不支持：{}", e.getMessage());

        return new BaseResponse<>(ResultCode.METHOD_NOT_ALLOWED);
    }

    /**
     * 请求资源不存在
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public BaseResponse<Void> handleNoHandlerFound(NoHandlerFoundException e) {

        log.warn("接口不存在：{}", e.getRequestURL());

        return new BaseResponse<>(ResultCode.NOT_FOUND);
    }

    /**
     * 兜底异常：上面都没匹配到的未知异常，统一记为系统内部错误
     */
    @ExceptionHandler(Exception.class)
    public BaseResponse<Void> handleException(Exception e) {

        log.error("系统内部错误：", e);

        return new BaseResponse<>(ResultCode.ERROR);
    }
}
