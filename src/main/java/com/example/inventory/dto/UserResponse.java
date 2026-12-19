package com.example.inventory.dto;

import com.example.inventory.entity.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserResponse(
        Long id,
        String username,
        Role role
) {}
