package com.rwanda.erp.common;

public class ApiException extends RuntimeException {
    public ApiException(String message) {
        super(message);
    }
}
