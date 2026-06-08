package com.example.btth_ss21.exception;

public class TokenRefreshException
        extends RuntimeException {

    public TokenRefreshException(String message) {
        super(message);
    }
}