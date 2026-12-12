package com.example.inventory.exception;

public class WrongPatameterExpception extends RuntimeException {
    public WrongPatameterExpception(){
        super("bad request (input parameter is wrong)"  );    }
}
