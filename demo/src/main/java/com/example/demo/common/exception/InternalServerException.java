package com.example.demo.common.exception;

public class InternalServerException extends RuntimeException { // 500
    public InternalServerException(String message) {
        super(message);
    }
}
