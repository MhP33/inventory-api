package com.example.inventory.service;

import com.example.inventory.entity.Role;
import com.example.inventory.entity.User;
import com.example.inventory.repository.UserRepository;
import com.example.inventory.security.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {
    @Mock
    private UserRepository userRepository;


    @InjectMocks
    private CustomUserDetailsService service;


    @Test
    void authParamTest() throws Exception {
        User user = new User();
        user.setUsername("mamad");
        user.setPasswordHash("$2a$10$fakeHash");
        user.setRole(Role.STAFF);
        when(userRepository.findByUsername("mamad")).thenReturn(Optional.of(user));
        UserDetails userDetails = service.loadUserByUsername("mamad");

        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_STAFF")));
        assertEquals("$2a$10$fakeHash", userDetails.getPassword());
        assertEquals("mamad", userDetails.getUsername());
    }

    @Test
    void authParamTestNoValidUserName() throws Exception {
        when(userRepository.findByUsername("mamad")).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("mamad"));

    }


}