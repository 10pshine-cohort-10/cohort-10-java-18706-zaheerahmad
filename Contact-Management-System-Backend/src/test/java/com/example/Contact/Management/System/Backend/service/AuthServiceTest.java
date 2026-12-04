package com.example.Contact.Management.System.Backend.service;

import com.example.Contact.Management.System.Backend.Repository.UserRepository;
import com.example.Contact.Management.System.Backend.dto.ChangePasswordRequest;
import com.example.Contact.Management.System.Backend.dto.LoginRequest;
import com.example.Contact.Management.System.Backend.dto.RegisterRequest;
import com.example.Contact.Management.System.Backend.entity.User;
import com.example.Contact.Management.System.Backend.exceptions.BadRequestException;
import com.example.Contact.Management.System.Backend.exceptions.DuplicateResourceException;
import com.example.Contact.Management.System.Backend.exceptions.ResourceNotFoundException;
import com.example.Contact.Management.System.Backend.services.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    // ---------- register ----------

    @Test
    void registerNormalizesInputAndHashesPassword() {
        when(userRepository.existsByEmail("ali@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashed");
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User saved = authService.register(
                new RegisterRequest("Ali", "Khan", "Ali@Example.com", "", "password123"));

        assertEquals("ali@example.com", saved.getEmail());
        assertNull(saved.getPhoneNumber());
        assertEquals("hashed", saved.getPassword());
    }

    @Test
    void registerRejectsDuplicateEmail() {
        when(userRepository.existsByEmail("ali@example.com")).thenReturn(true);
        var request = new RegisterRequest("Ali", "Khan", "ali@example.com", null, "password123");

        assertThrows(DuplicateResourceException.class, () -> authService.register(request));
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void registerRejectsDuplicatePhone() {
        when(userRepository.existsByPhoneNumber("+923001234567")).thenReturn(true);
        var request = new RegisterRequest("Ali", "Khan", null, "+923001234567", "password123");

        DuplicateResourceException ex =
                assertThrows(DuplicateResourceException.class, () -> authService.register(request));

        assertEquals("Phone number is already registered", ex.getMessage());
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void registerMapsUniqueConstraintRaceToDuplicate() {
        when(passwordEncoder.encode("password123")).thenReturn("hashed");
        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(new DataIntegrityViolationException("unique violation"));
        var request = new RegisterRequest("Ali", "Khan", "ali@example.com", null, "password123");

        DuplicateResourceException ex =
                assertThrows(DuplicateResourceException.class, () -> authService.register(request));

        assertEquals("Email is already registered", ex.getMessage());
    }

    @Test
    void registerRaceWithPhoneOnlyNamesPhone() {
        when(passwordEncoder.encode("password123")).thenReturn("hashed");
        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(new DataIntegrityViolationException("unique violation"));
        var request = new RegisterRequest("Ali", "Khan", null, "+923001234567", "password123");

        DuplicateResourceException ex =
                assertThrows(DuplicateResourceException.class, () -> authService.register(request));

        assertEquals("Phone number is already registered", ex.getMessage());
    }

    @Test
    void registerRaceWithEmailAndPhoneGivesGenericMessage() {
        when(passwordEncoder.encode("password123")).thenReturn("hashed");
        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(new DataIntegrityViolationException("unique violation"));
        var request = new RegisterRequest("Ali", "Khan", "ali@example.com", "+923001234567", "password123");

        DuplicateResourceException ex =
                assertThrows(DuplicateResourceException.class, () -> authService.register(request));

        assertEquals("Email or phone number is already registered", ex.getMessage());
    }

    @Test
    void registerRejectsPasswordOverBcryptByteLimit() {
        String tooLong = "é".repeat(37); // 37 characters, 74 UTF-8 bytes
        var request = new RegisterRequest("Ali", "Khan", "ali@example.com", null, tooLong);

        assertThrows(BadRequestException.class, () -> authService.register(request));
        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void registerAcceptsPasswordAtBcryptByteLimit() {
        String exactly72Bytes = "é".repeat(36); // 36 characters, 72 UTF-8 bytes
        when(passwordEncoder.encode(exactly72Bytes)).thenReturn("hashed");
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User saved = authService.register(
                new RegisterRequest("Ali", "Khan", "ali@example.com", null, exactly72Bytes));

        assertEquals("hashed", saved.getPassword());
    }

    // ---------- login ----------

    @Test
    void loginWithEmailSucceeds() {
        User user = userWithPassword("hashed");
        when(userRepository.findByEmail("ali@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "hashed")).thenReturn(true);

        assertSame(user, authService.login(new LoginRequest("Ali@Example.com", "password123")));
    }

    @Test
    void loginWithPhoneSucceeds() {
        User user = userWithPassword("hashed");
        when(userRepository.findByPhoneNumber("+923001234567")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "hashed")).thenReturn(true);

        assertSame(user, authService.login(new LoginRequest("+923001234567", "password123")));
    }

    @Test
    void loginWithWrongPasswordFails() {
        User user = userWithPassword("hashed");
        when(userRepository.findByEmail("ali@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequest("ali@example.com", "wrong")));
    }

    @Test
    void loginWithUnknownUserFails() {
        when(userRepository.findByEmail("nobody@example.com")).thenReturn(Optional.empty());

        assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequest("nobody@example.com", "password123")));
    }

    @Test
    void emailLookupIgnoresDefaultLocale() {
        Locale original = Locale.getDefault();
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        try {
            User user = userWithPassword("hashed");
            when(userRepository.findByEmail("ali@example.com")).thenReturn(Optional.of(user));
            when(passwordEncoder.matches("password123", "hashed")).thenReturn(true);

            assertSame(user, authService.login(new LoginRequest("ALI@Example.com", "password123")));
        } finally {
            Locale.setDefault(original);
        }
    }

    // ---------- change password ----------

    @Test
    void changePasswordSucceeds() {
        User user = userWithPassword("oldHash");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldpassword", "oldHash")).thenReturn(true);
        when(passwordEncoder.encode("newpassword1")).thenReturn("newHash");

        authService.changePassword(1L, new ChangePasswordRequest("oldpassword", "newpassword1"));

        assertEquals("newHash", user.getPassword());
    }

    @Test
    void changePasswordRejectsWrongCurrentPassword() {
        User user = userWithPassword("oldHash");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "oldHash")).thenReturn(false);

        assertThrows(BadRequestException.class,
                () -> authService.changePassword(1L, new ChangePasswordRequest("wrong", "newpassword1")));
        verify(passwordEncoder, never()).encode(any());
        assertEquals("oldHash", user.getPassword());
    }

    @Test
    void changePasswordRejectsNewPasswordOverBcryptByteLimit() {
        User user = userWithPassword("oldHash");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldpassword", "oldHash")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> authService.changePassword(
                1L, new ChangePasswordRequest("oldpassword", "é".repeat(37))));
        verify(passwordEncoder, never()).encode(any());
        assertEquals("oldHash", user.getPassword());
    }

    // ---------- getUser ----------

    @Test
    void getUserThrowsWhenMissing() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> authService.getUser(99L));
    }

    private User userWithPassword(String hash) {
        User user = new User();
        user.setPassword(hash);
        return user;
    }
}
