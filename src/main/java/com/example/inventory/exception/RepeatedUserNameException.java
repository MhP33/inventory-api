package com.example.inventory.exception;

public class RepeatedUserNameException extends RuntimeException {
    public RepeatedUserNameException( String username) {
        super("this username is already exists");
    }
}
