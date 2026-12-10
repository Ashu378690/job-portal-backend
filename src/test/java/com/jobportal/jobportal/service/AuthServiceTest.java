package com.jobportal.jobportal.service;

import com.jobportal.jobportal.dto.LoginRequest;
import com.jobportal.jobportal.dto.LoginResponse;
import com.jobportal.jobportal.dto.RegisterRequest;
import com.jobportal.jobportal.dto.UserResponse;
import com.jobportal.jobportal.entity.Role;
import com.jobportal.jobportal.entity.User;
import com.jobportal.jobportal.exception.DuplicateResourceException;
import com.jobportal.jobportal.exception.InvalidCredentialsException;
import com.jobportal.jobportal.repository.UserRepository;
import com.jobportal.jobportal.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest() {
        RegisterRequest r = new RegisterRequest();
        r.setName("Test User");
        r.setEmail("test@gmail.com");
        r.setPassword("Pass@123");
        r.setRole(Role.CANDIDATE);
        return r;
    }

    private LoginRequest loginRequest(String password) {
        LoginRequest r = new LoginRequest();
        r.setEmail("test@gmail.com");
        r.setPassword(password);
        return r;
    }

    private User savedUser() {
        User u = new User();
        u.setId(1L);
        u.setName("Test User");
        u.setEmail("test@gmail.com");
        u.setPassword("ENCODED");
        u.setRole(Role.CANDIDATE);
        return u;
    }

    @Test
    void register_duplicateEmail_throwsException() {
        when(userRepository.existsByEmail("test@gmail.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> authService.register(registerRequest()));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void register_success_savesUserWithEncodedPassword() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode("Pass@123")).thenReturn("ENCODED");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse response = authService.register(registerRequest());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());

        assertEquals("ENCODED", captor.getValue().getPassword());   // plain password save nahi hua
        assertEquals("test@gmail.com", response.getEmail());
    }

    @Test
    void login_unknownEmail_throwsInvalidCredentials() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(loginRequest("Pass@123")));
    }

    @Test
    void login_wrongPassword_throwsInvalidCredentials() {
        when(userRepository.findByEmail("test@gmail.com")).thenReturn(Optional.of(savedUser()));
        when(passwordEncoder.matches("wrong", "ENCODED")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(loginRequest("wrong")));
    }

    @Test
    void login_success_returnsToken() {
        when(userRepository.findByEmail("test@gmail.com")).thenReturn(Optional.of(savedUser()));
        when(passwordEncoder.matches("Pass@123", "ENCODED")).thenReturn(true);
        when(jwtUtil.generateToken(any(), any())).thenReturn("TOKEN");

        LoginResponse response = authService.login(loginRequest("Pass@123"));

        assertEquals("TOKEN", response.getToken());
        assertEquals("Bearer", response.getTokenType());
    }
}