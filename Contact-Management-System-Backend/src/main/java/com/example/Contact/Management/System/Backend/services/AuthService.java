package com.example.Contact.Management.System.Backend.services;

import com.example.Contact.Management.System.Backend.Repository.UserRepository;
import com.example.Contact.Management.System.Backend.dto.ChangePasswordRequest;
import com.example.Contact.Management.System.Backend.dto.LoginRequest;
import com.example.Contact.Management.System.Backend.dto.RegisterRequest;
import com.example.Contact.Management.System.Backend.entity.User;
import com.example.Contact.Management.System.Backend.exceptions.BadRequestException;
import com.example.Contact.Management.System.Backend.exceptions.DuplicateResourceException;
import com.example.Contact.Management.System.Backend.exceptions.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private static final int BCRYPT_MAX_PASSWORD_BYTES = 72;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        String phone = normalizePhone(request.phoneNumber());

        if (email != null && userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email is already registered");
        }
        if (phone != null && userRepository.existsByPhoneNumber(phone)) {
            throw new DuplicateResourceException("Phone number is already registered");
        }

        requirePasswordWithinBcryptLimit(request.password());

        User user = new User();
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(email);
        user.setPhoneNumber(phone);
        user.setPassword(passwordEncoder.encode(request.password()));

        try {
            User saved = userRepository.saveAndFlush(user);
            log.info("User registered: id={}", saved.getId());
            return saved;
        } catch (DataIntegrityViolationException ex) {
            // A concurrent request registered the same email or phone after our exists check.
            log.warn("Registration rejected by unique constraint");
            throw new DuplicateResourceException(duplicateMessage(email, phone));
        }
    }

    @Transactional(readOnly = true)
    public User login(LoginRequest request) {
        String identifier = request.identifier().trim();
        Optional<User> found = identifier.contains("@")
                ? userRepository.findByEmail(identifier.toLowerCase(Locale.ROOT))
                : userRepository.findByPhoneNumber(identifier);

        User user = found
                .filter(u -> passwordEncoder.matches(request.password(), u.getPassword()))
                .orElseThrow(() -> {
                    log.warn("Failed login attempt");
                    return new BadCredentialsException("Invalid credentials");
                });

        log.info("User logged in: id={}", user.getId());
        return user;
    }

    @Transactional(readOnly = true)
    public User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = getUser(userId);

        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            log.warn("Password change rejected, wrong current password: userId={}", userId);
            throw new BadRequestException("Current password is incorrect");
        }

        requirePasswordWithinBcryptLimit(request.newPassword());

        user.setPassword(passwordEncoder.encode(request.newPassword()));
        log.info("Password changed: userId={}", userId);
    }

    private void requirePasswordWithinBcryptLimit(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_PASSWORD_BYTES) {
            throw new BadRequestException("Password is too long (maximum 72 bytes in UTF-8)");
        }
    }

    private String duplicateMessage(String email, String phone) {
        if (email != null && phone == null) {
            return "Email is already registered";
        }
        if (phone != null && email == null) {
            return "Phone number is already registered";
        }
        return "Email or phone number is already registered";
    }

    private String normalizeEmail(String email) {
        return (email == null || email.isBlank()) ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizePhone(String phone) {
        return (phone == null || phone.isBlank()) ? null : phone.trim();
    }
}