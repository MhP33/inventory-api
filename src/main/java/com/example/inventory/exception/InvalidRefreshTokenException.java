package com.example.inventory.exception;

public class InvalidRefreshTokenException extends RuntimeException {
    public InvalidRefreshTokenException(String string) {
        super("refresh token is expired or invalid " + string);
    }
}
