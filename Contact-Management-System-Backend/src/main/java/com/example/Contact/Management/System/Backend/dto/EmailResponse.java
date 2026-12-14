package com.example.Contact.Management.System.Backend.dto;

import com.example.Contact.Management.System.Backend.entity.ContactEmail;
import com.example.Contact.Management.System.Backend.entity.ContactLabel;

public record EmailResponse(Long id, String email, ContactLabel label) {

    public static EmailResponse from(ContactEmail contactEmail) {
        return new EmailResponse(contactEmail.getId(), contactEmail.getEmail(), contactEmail.getLabel());
    }
}