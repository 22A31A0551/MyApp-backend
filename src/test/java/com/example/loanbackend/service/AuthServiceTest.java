package com.example.loanbackend.service;

import com.example.loanbackend.dto.AuthRequest;
import com.example.loanbackend.dto.AuthResponse;
import com.example.loanbackend.model.User;
import com.example.loanbackend.repository.UserRepository;
import com.example.loanbackend.security.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private AuthService authService;

    private AuthRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleRequest = new AuthRequest("9876543210", "plainPassword123");
    }

    @Test
    void testRegisterNewUserSuccess() {
        when(userRepository.existsByPhone("9876543210")).thenReturn(false);
        when(passwordEncoder.encode("plainPassword123")).thenReturn("$2a$10$hashedPassword");

        String result = authService.register(sampleRequest);

        assertEquals("Registered successfully ✅", result);
        verify(passwordEncoder).encode("plainPassword123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testRegisterMissingFieldsFails() {
        String result = authService.register(new AuthRequest("  ", "pass"));

        assertEquals("Phone and password are required ❌", result);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testRegisterExistingUserFails() {
        when(userRepository.existsByPhone("9876543210")).thenReturn(true);

        String result = authService.register(sampleRequest);

        assertEquals("User already exists ❌", result);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testLoginWithBcryptHashedPassword() {
        User existingUser = new User();
        existingUser.setPhone("9876543210");
        existingUser.setPassword("$2a$10$alreadyHashedPassword");

        when(userRepository.findByPhone("9876543210")).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("plainPassword123", "$2a$10$alreadyHashedPassword")).thenReturn(true);
        when(jwtUtils.generateToken("9876543210")).thenReturn("mock.jwt.token");

        Optional<AuthResponse> response = authService.login(sampleRequest);

        assertTrue(response.isPresent());
        assertEquals("mock.jwt.token", response.get().getToken());
        assertEquals("9876543210", response.get().getPhone());
    }

    @Test
    void testLoginWithLegacyPlaintextPasswordAutoUpgradesToBcrypt() {
        User legacyUser = new User();
        legacyUser.setPhone("9876543210");
        legacyUser.setPassword("plainPassword123");

        when(userRepository.findByPhone("9876543210")).thenReturn(Optional.of(legacyUser));
        when(passwordEncoder.encode("plainPassword123")).thenReturn("$2a$10$newlyHashedPassword");
        when(jwtUtils.generateToken("9876543210")).thenReturn("mock.jwt.token");

        Optional<AuthResponse> response = authService.login(sampleRequest);

        assertTrue(response.isPresent());
        assertEquals("mock.jwt.token", response.get().getToken());
        assertEquals("$2a$10$newlyHashedPassword", legacyUser.getPassword());
        verify(userRepository).save(legacyUser);
    }

    @Test
    void testLoginWithWrongPasswordFails() {
        User existingUser = new User();
        existingUser.setPhone("9876543210");
        existingUser.setPassword("$2a$10$hashedPassword");

        when(userRepository.findByPhone("9876543210")).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        Optional<AuthResponse> response = authService.login(sampleRequest);

        assertTrue(response.isEmpty());
    }

    @Test
    void testLoginWithNonExistentPhoneFails() {
        when(userRepository.findByPhone("9876543210")).thenReturn(Optional.empty());

        Optional<AuthResponse> response = authService.login(sampleRequest);

        assertTrue(response.isEmpty());
    }
}
