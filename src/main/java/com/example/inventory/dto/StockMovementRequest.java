package com.example.inventory.dto;
import com.example.inventory.entity.MovementType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StockMovementRequest(@NotNull(message = "productId is required")
                                   @Min(value = 1, message = "productId cannot be negative or Zero")
                                   Long productId,
                                   @NotNull(message = "warehouseId is required")
                                   @Min(value = 1, message = "warehouseId cannot be negative or Zero")
                                   Long warehouseId,
                                   @NotNull(message = "movement type is required IN or OUT")
                                   MovementType type,
                                   @NotNull(message = "amount is required")
                                   @Min(value = 1, message = "amount cannot be negative or zero")
                                   @Max(value = 10000, message = "amount is too large")
                                   Integer amount) {

}
