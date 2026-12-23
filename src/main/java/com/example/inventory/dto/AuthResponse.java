package com.example.inventory.dto;

import com.example.inventory.entity.Role;

public record AuthResponse(
        String accessToken,
       String tokenType,
        String username,
        Role role
) { public AuthResponse(String accessToken, String username, Role role){ this(accessToken , "Bearer" , username,role); }
}
