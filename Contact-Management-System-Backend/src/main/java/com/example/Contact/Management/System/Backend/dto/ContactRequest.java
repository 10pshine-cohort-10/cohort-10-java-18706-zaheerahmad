package com.example.Contact.Management.System.Backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ContactRequest(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @Size(max = 100) String title,
        @NotNull @Valid List<EmailRequest> emails,
        @NotNull @Valid List<PhoneRequest> phones
) {

    public ContactRequest {
        emails = emails == null ? List.of() : emails;
        phones = phones == null ? List.of() : phones;
    }
}