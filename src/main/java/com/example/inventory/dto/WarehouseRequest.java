package com.example.inventory.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record WarehouseRequest(
        @NotBlank( message = "Name is required")
        @Size(min = 2,max = 50, message = "Name must have 2 characters at Least (Max=50)")
        String name,
        @Size(min = 2,max = 50, message = "location must have 2 characters at Least (Max=50)")
        String location) {
    public WarehouseRequest{ if (name != null){ name = name.trim();} if (location != null){ location = location.trim();}}
}
