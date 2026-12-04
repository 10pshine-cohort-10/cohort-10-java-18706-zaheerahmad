package com.example.Contact.Management.System.Backend.controller;


import com.example.Contact.Management.System.Backend.Controller.AuthController;
import com.example.Contact.Management.System.Backend.dto.AuthResponse;
import com.example.Contact.Management.System.Backend.dto.ChangePasswordRequest;
import com.example.Contact.Management.System.Backend.dto.RegisterRequest;
import com.example.Contact.Management.System.Backend.dto.UserResponse;
import com.example.Contact.Management.System.Backend.entity.User;
import com.example.Contact.Management.System.Backend.services.AuthService;
import com.example.Contact.Management.System.Backend.services.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthController controller;

    @Test
    void registerReturns201WithToken() {
        User user = new User();
        user.setFirstName("Ali");
        when(authService.register(any())).thenReturn(user);
        when(jwtService.generateToken(user)).thenReturn("token");
        when(jwtService.getExpirationSeconds()).thenReturn(3600L);

        ResponseEntity<AuthResponse> response = controller.register(
                new RegisterRequest("Ali", "Khan", "ali@example.com", null, "password123"));

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("token", response.getBody().accessToken());
        assertEquals("Bearer", response.getBody().tokenType());
    }

    @Test
    void meReturnsCurrentUser() {
        User user = new User();
        user.setFirstName("Ali");
        when(authService.getUser(1L)).thenReturn(user);

        UserResponse response = controller.me(jwtForUser("1"));

        assertEquals("Ali", response.firstName());
    }

    @Test
    void changePasswordReturns204() {
        var request = new ChangePasswordRequest("oldpassword", "newpassword1");

        ResponseEntity<Void> response = controller.changePassword(jwtForUser("1"), request);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(authService).changePassword(1L, request);
    }

    private Jwt jwtForUser(String userId) {
        return Jwt.withTokenValue("token").header("alg", "HS256").subject(userId).build();
    }
}
