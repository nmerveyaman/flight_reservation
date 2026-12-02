package com.example.demo.common.exception;

public class ForbiddenException extends RuntimeException { // 403
    public ForbiddenException(String message) {
        super(message);
    }
}
