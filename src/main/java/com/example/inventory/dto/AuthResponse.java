package com.example.inventory.dto;

import com.example.inventory.entity.Role;

public record AuthResponse(
        String accessToken,
       String tokenType,
        String username,
        Role role,
        String refreshToken
) { public AuthResponse(String accessToken, String username, Role role,String refreshToken){ this(accessToken , "Bearer" , username,role,refreshToken); }
}
