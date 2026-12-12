package com.example.inventory.exception;

public class WrongParameterException extends RuntimeException {
    public WrongParameterException(String message){
        super("bad request " + message  );    }
}
