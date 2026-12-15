package com.springboot2.common.enums;

/**
 * @description 业务响应状态码枚举类
 * @author hhuabin
 * @date 2026-10-10 11:42
 */
public enum ResultCode {

    // ==================== 成功 ====================

    SUCCESS(0, "操作成功"),

    // ==================== 通用错误 ====================

    ERROR(-1, "系统内部错误"),

    // ==================== 请求错误 400xx ====================
    PARAM_ERROR(40000, "请求参数错误"),
    UNAUTHORIZED(40001, "未登录或登录凭证无效"),
    FORBIDDEN(40003, "无权访问该资源"),
    NOT_FOUND(40004, "请求的资源不存在"),
    METHOD_NOT_ALLOWED(40005, "请求方式不支持"),

    // ==================== 服务端错误 500xx ====================
    INTERNAL_SERVER_ERROR(50000, "服务器内部错误"),
    BAD_GATEWAY(50002, "网关错误"),
    SERVICE_UNAVAILABLE(50003, "服务暂不可用"),

    // ==================== 业务错误 ====================
    // ==================== 登录认证 110xx ====================
    LOGIN_FAILED(11001, "用户名或密码错误"),
    USER_NOT_FOUND(11002, "用户不存在"),
    USERNAME_ALREADY_EXISTS(11003, "用户名已存在"),
    TOKEN_EXPIRED(11004, "登录凭证已过期"),
    TOKEN_INVALID(11005, "登录凭证无效"),
    TOKEN_MISSING(11006, "缺少登录凭证");

    /**
     * 业务响应码
     */
    private final int code;

    /**
     * 默认响应消息
     */
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
