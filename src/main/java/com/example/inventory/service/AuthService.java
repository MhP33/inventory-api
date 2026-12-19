package com.example.inventory.service;

import com.example.inventory.config.PasswordConfig;
import com.example.inventory.dto.RegisterRequest;
import com.example.inventory.dto.UserResponse;
import com.example.inventory.entity.Role;
import com.example.inventory.entity.User;
import com.example.inventory.exception.RepeatedCategoryNameException;
import com.example.inventory.exception.RepeatedUserNameException;
import com.example.inventory.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    @Transactional
    public UserResponse createUser(RegisterRequest request) {
        boolean userAlreadyExits = userRepository.existsByUserName(request.username());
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


}
