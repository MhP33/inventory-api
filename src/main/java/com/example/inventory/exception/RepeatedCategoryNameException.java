package com.example.inventory.exception;

public class RepeatedCategoryNameException extends RuntimeException {
    public RepeatedCategoryNameException(String inputName) {
        super("this name is already exist:" +  " your input name : " +inputName);
    }
}
