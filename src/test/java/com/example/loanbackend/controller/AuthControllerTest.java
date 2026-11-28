package com.example.loanbackend.controller;

import com.example.loanbackend.dto.AuthRequest;
import com.example.loanbackend.dto.AuthResponse;
import com.example.loanbackend.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private AuthRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleRequest = new AuthRequest("9876543210", "plainPassword123");
    }

    @Test
    void testRegisterDelegatesToService() {
        when(authService.register(sampleRequest)).thenReturn("Registered successfully ✅");

        String result = authController.register(sampleRequest);

        assertEquals("Registered successfully ✅", result);
        verify(authService).register(sampleRequest);
    }

    @Test
    void testLoginSuccessReturnsOkWithAuthResponse() {
        AuthResponse expectedResponse = new AuthResponse("mock.jwt.token", 1L, "9876543210", "Login successful");
        when(authService.login(sampleRequest)).thenReturn(Optional.of(expectedResponse));

        ResponseEntity<?> response = authController.login(sampleRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());
        verify(authService).login(sampleRequest);
    }

    @Test
    void testLoginFailureReturnsUnauthorized() {
        when(authService.login(sampleRequest)).thenReturn(Optional.empty());

        ResponseEntity<?> response = authController.login(sampleRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNull(response.getBody());
        verify(authService).login(sampleRequest);
    }
}
