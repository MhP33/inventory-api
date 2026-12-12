package com.example.inventory.exception;

public class WrongParameterException extends RuntimeException {
    public WrongParameterException(){
        super("bad request (input parameter is wrong)"  );    }
}
