package com.example.inventory.service;

import com.example.inventory.dto.AuthResponse;
import com.example.inventory.dto.LoginRequest;
import com.example.inventory.dto.RegisterRequest;
import com.example.inventory.dto.UserResponse;
import com.example.inventory.entity.Role;
import com.example.inventory.entity.User;
import com.example.inventory.exception.RepeatedUserNameException;
import com.example.inventory.repository.UserRepository;
import com.example.inventory.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;


    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }


    @Transactional
    public UserResponse createUser(RegisterRequest request) {
        boolean userAlreadyExits = userRepository.existsByUsername(request.username());
        if (userAlreadyExits) {
            throw new RepeatedUserNameException(request.username());
        }
        User newUser = new User();
        newUser.setRole(Role.STAFF);
        newUser.setUsername(request.username());
        newUser.setPasswordHash(passwordEncoder.encode(request.password()));
        User createdUser = userRepository.save(newUser);
        return new UserResponse(createdUser.getId(), createdUser.getUsername(), createdUser.getRole());
    }


    @Transactional
    public AuthResponse loginUser(LoginRequest loginRequest){
         authenticationManager.authenticate(new UsernamePasswordAuthenticationToken
                 (loginRequest.username(),loginRequest.password()));

        User user= userRepository.findByUsername(loginRequest.username())
                .orElseThrow(()-> new BadCredentialsException("invalid credentials"));

        String token = jwtService.generateAccessToken(user.getUsername(),user.getRole());
        return new AuthResponse(token, user.getUsername(), user.getRole());

    }


}
