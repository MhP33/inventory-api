package com.example.inventory.exception;

public class RepeatedWarehouseNameException extends RuntimeException {
    public RepeatedWarehouseNameException(String inputName) {
        super("this name is already exist:" +  " your input name : " +inputName);
    }
}
