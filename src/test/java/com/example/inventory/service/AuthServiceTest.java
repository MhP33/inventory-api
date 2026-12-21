package com.example.inventory.service;
import com.example.inventory.dto.RegisterRequest;
import com.example.inventory.dto.UserResponse;
import com.example.inventory.entity.Role;
import com.example.inventory.entity.User;
import com.example.inventory.exception.RepeatedUserNameException;
import com.example.inventory.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Spy
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @InjectMocks
    private AuthService authService;


    @Test
    void createUser_hashesPasswordAndAssignsStaff_whenRequestIsValid() throws Exception {

        RegisterRequest request = new RegisterRequest(" alireza ", "alireza1111");
        when(userRepository.existsByUsername("alireza")).thenReturn(false);
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        UserResponse response = authService.createUser(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());

        User saved = captor.getValue();
        assertNotEquals("alireza1111", saved.getPasswordHash());
        assertTrue(passwordEncoder.matches("alireza1111", saved.getPasswordHash()));
        assertEquals(Role.STAFF, saved.getRole());
        assertEquals(Role.STAFF, response.role());
        assertEquals("alireza",response.username());

    }

    @Test
    void createUser_throwsRepeatedUserName_whenUsernameAlreadyExists() throws Exception {
        RegisterRequest request = new RegisterRequest(" alireza ", "alireza1111");
        when(userRepository.existsByUsername(request.username())).thenReturn(true);
        assertThrows(RepeatedUserNameException.class, () -> authService.createUser(request));
        verify(userRepository, never()).save(any());
    }


    @Test
    void createUser_producesDifferentValidHashes_whenSamePasswordUsedTwice() throws Exception {
        RegisterRequest request = new RegisterRequest(" alireza ", "alireza1111");
        RegisterRequest request2 = new RegisterRequest(" mahdi ", "alireza1111");

        when(userRepository.existsByUsername("alireza")).thenReturn(false);
        when(userRepository.existsByUsername("mahdi")).thenReturn(false);
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = authService.createUser(request);
        UserResponse response2 = authService.createUser(request2);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository,times(2)).save(captor.capture());

        List<User> userList = captor.getAllValues();
        User saved = userList.get(0);
        User saved2 = userList.get(1);

        assertNotEquals(saved2.getPasswordHash(), saved.getPasswordHash());
        assertTrue(passwordEncoder.matches("alireza1111", saved.getPasswordHash()));
        assertTrue(passwordEncoder.matches("alireza1111", saved2.getPasswordHash()));

    }



}