package com.example.demo.common.exception;

public class ConflictException extends RuntimeException {//409
    public ConflictException(String message) {
        super(message);



    }
}
