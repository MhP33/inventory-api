package com.example.inventory.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record CategoryRequest(
        @NotBlank( message = "Name is required")
        @Size(min = 2,max = 50, message = "Name must have 2 characters at Least (Max=50)")
        String name) {
      public CategoryRequest{ if (name != null){ name = name().trim();} }
}
