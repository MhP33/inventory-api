package com.example.inventory.exception;

public class WarehouseNotFoundException extends RuntimeException {
    public WarehouseNotFoundException(Long id) {
        super("warehouse Not Found : " + id + " ");
    }
}
