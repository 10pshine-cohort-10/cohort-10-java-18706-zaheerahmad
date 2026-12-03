package com.example.Contact.Management.System.Backend.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegisterRequestTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validWithEmailOnly() {
        var request = new RegisterRequest("rayyan", "Khan", "ali@example.com", null, "password123");
        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void validWithPhoneOnly() {
        var request = new RegisterRequest("zaheer", "Khan", null, "+923001234567", "password123");
        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void invalidWithoutEmailAndPhone() {
        var request = new RegisterRequest("ahmad", "Khan", null, null, "password123");
        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void invalidWithShortPasswordAndBadEmail() {
        var request = new RegisterRequest("Ali", "Khan", "not-an-email", null, "short");
        assertTrue(validator.validate(request).size() >= 2);
    }
}