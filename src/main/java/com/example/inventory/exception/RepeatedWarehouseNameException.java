package com.example.inventory.exception;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RepeatedWarehouseNameException extends RuntimeException {
    public RepeatedWarehouseNameException(String inputName) {
        super("this name is already exist:" +  " your input name : " +inputName);
    }
}
