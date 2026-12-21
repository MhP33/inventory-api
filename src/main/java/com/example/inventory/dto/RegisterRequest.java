package com.example.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "username cant be empty")
        @Size(min =3,max = 30,message = "username should have 3 to 30 characters")
        String username,
        @NotBlank(message = "password cant be blank")
        @Size(min = 8,max = 64,message = "password should have 8 to 64 characters")
        String password
) { public RegisterRequest{if(username != null){username = username.trim();}}

        @Override
        public String toString() {
                return "RegisterRequest{" +
                        "username='" + username + '\'' +
                        ", password='" + "****" + '\'' +
                        '}';
        }
}
