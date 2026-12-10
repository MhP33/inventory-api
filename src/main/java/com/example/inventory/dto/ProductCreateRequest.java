package com.example.inventory.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductCreateRequest(@NotBlank(message = "name is required")
                                   @Size(min = 2, max = 100, message = " name character should be 2 and 50 ")
                                   String name,
                                   @NotNull(message = "price is required")
                                   @Min(value = 0, message = "price cannot be negative")
                                   BigDecimal price,
                                   @NotNull(message = "quantity is required")
                                   @Min(value = 0, message = "quantity cannot be negative")
                                   @Max(value = 10000,message = "lower quantity required")
                                   Integer quantity,
                                   @NotNull(message = "categoryId is required")
                                   Long categoryId) {
    public ProductCreateRequest{if (name != null){ name = name.trim();} }
}
