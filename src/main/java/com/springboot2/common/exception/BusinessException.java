package com.springboot2.common.exception;

import com.springboot2.common.enums.ResultCode;
import lombok.Getter;

/**
 * @description 业务异常。Service 层主动抛出，由全局异常处理器统一兜底
 * @author hhuabin
 * @date 2026-12-15 15:41
 */
public class BusinessException extends RuntimeException {

    /** 业务响应码 */
    private final int code;

    public int getCode() {
        return code;
    }

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
