package com.example.Contact.Management.System.Backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @Email @Size(max = 255) String email,
        @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "must be 7 to 15 digits, optionally starting with +")
        String phoneNumber,
        @NotBlank @Size(min = 8, max = 72) String password
) {

    @JsonIgnore
    @AssertTrue(message = "either email or phone number is required")
    public boolean isEmailOrPhoneProvided() {
        return email != null && !email.isBlank()
                || phoneNumber != null && !phoneNumber.isBlank();
    }
}