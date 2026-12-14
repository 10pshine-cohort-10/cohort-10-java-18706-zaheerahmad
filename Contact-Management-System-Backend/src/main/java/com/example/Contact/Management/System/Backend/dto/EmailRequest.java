package com.example.Contact.Management.System.Backend.dto;

import com.example.Contact.Management.System.Backend.entity.ContactLabel;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EmailRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotNull ContactLabel label
) {
}