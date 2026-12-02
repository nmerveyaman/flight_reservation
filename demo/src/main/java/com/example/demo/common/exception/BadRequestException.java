package com.example.demo.common.exception;

public class BadRequestException extends RuntimeException { // 400
    public BadRequestException(String message) {
        super(message);
    }
}
