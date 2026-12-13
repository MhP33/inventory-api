package com.example.inventory.exception;

public class StockMovementNotFoundException extends RuntimeException {
    public StockMovementNotFoundException(Long id) {
        super("stock movement not found " +" "+id+" ");
    }
}

