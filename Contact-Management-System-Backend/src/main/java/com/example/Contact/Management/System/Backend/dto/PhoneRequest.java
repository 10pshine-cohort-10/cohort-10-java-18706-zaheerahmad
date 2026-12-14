package com.example.Contact.Management.System.Backend.dto;

import com.example.Contact.Management.System.Backend.entity.ContactLabel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record PhoneRequest(
        @NotBlank
        @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "must be 7 to 15 digits, optionally starting with +")
        String phoneNumber,
        @NotNull ContactLabel label
) {
}