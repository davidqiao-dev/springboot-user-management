package com.qiao.usermanagement.exception;

public abstract class AppException
        extends RuntimeException {

    protected AppException(String message) {
        super(message);
    }
}
