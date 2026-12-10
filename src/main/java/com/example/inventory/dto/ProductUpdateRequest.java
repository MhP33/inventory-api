package com.example.inventory.dto;
import com.example.inventory.entity.Category;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductUpdateRequest(@NotBlank(message = "name is required")
                                   @Size(min = 2, max = 50, message = " name charackter should be 2 and 50 ")
                                   String name,
                                   @NotNull(message = "price is required")
                                   @Min(value = 0, message = "price cannot be negative")
                                   BigDecimal price,
                                   @NotNull(message = "categoryId is required")
                                   Long categoryId) {
}
