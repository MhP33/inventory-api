package com.example.inventory.exception;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RepeatedUserNameException extends RuntimeException {
    public RepeatedUserNameException( String username) {
        super("this username is already exists");
    }
}
