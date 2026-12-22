package com.example.inventory.dto;

import com.example.inventory.entity.Role;

public record UserResponse(
        Long id,
        String username,
        Role role
) {}
