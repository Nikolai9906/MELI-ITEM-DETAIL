package com.hackerrank.sample.application.exception;


public class BadResourceRequestException extends RuntimeException {
    public BadResourceRequestException(String msg) {
        super(msg);
    }
}
