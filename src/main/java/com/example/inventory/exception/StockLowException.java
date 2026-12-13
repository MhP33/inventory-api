package com.example.inventory.exception;

public class StockLowException extends RuntimeException {
    public StockLowException(Integer quantity,Integer requestQuantity) {
        super("stock is lower than your request current stock is :" + quantity+ "||" + "user request : " + requestQuantity);
    }
}
