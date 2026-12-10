package com.example.inventory.exception;

public class RepeatedProductNameException extends RuntimeException {
    public RepeatedProductNameException(String inputName) {
        super("this name is already exist:" +  " your input name : " +inputName);
    }
}
