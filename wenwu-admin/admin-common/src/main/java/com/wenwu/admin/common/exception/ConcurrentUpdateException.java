package com.wenwu.admin.common.exception;

public class ConcurrentUpdateException extends AppException {
    public ConcurrentUpdateException(String message) {
        super(409, message);
    }
}
