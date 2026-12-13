package com.example.inventory.exception;

public class StockLowException extends RuntimeException {
  public StockLowException(String message) {
    super(message);
  }
}
