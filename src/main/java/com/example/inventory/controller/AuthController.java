package com.example.inventory.controller;

import com.example.inventory.dto.RegisterRequest;
import com.example.inventory.dto.UserResponse;
import com.example.inventory.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }


    @PostMapping("/register")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody RegisterRequest request){
         UserResponse response = authService.createUser(request);

         return ResponseEntity.ok().body(response);
    }



}
