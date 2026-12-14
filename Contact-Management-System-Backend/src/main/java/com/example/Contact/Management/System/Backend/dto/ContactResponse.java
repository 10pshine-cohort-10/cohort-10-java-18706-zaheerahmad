package com.example.Contact.Management.System.Backend.dto;

import com.example.Contact.Management.System.Backend.entity.Contact;

import java.util.List;

public record ContactResponse(
        Long id,
        String firstName,
        String lastName,
        String title,
        List<EmailResponse> emails,
        List<PhoneResponse> phones
) {

    public static ContactResponse from(Contact contact) {
        return new ContactResponse(
                contact.getId(),
                contact.getFirstName(),
                contact.getLastName(),
                contact.getTitle(),
                contact.getEmails().stream().map(EmailResponse::from).toList(),
                contact.getPhones().stream().map(PhoneResponse::from).toList());
    }
}