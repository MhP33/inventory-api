package com.example.inventory.exception;

public class ProductNotFoundException extends RuntimeException{
    public ProductNotFoundException(Long id){
        super("Category Not Found : " + id + " ");
    }
}
