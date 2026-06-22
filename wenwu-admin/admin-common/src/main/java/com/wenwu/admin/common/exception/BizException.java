package com.wenwu.admin.common.exception;

/**
 * 业务异常（400）
 */
public class BizException extends AppException {
    public BizException(String message) {
        super(400, message);
    }
}
