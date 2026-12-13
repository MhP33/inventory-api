package com.example.inventory.exception;

public class StockMovementNotFoundException extends RuntimeException {
  public StockMovementNotFoundException(String message) {
    super(message);
  }
}
