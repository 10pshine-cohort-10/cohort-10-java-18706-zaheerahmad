package com.example.Contact.Management.System.Backend.dto;

import com.example.Contact.Management.System.Backend.entity.ContactLabel;
import com.example.Contact.Management.System.Backend.entity.ContactPhone;

public record PhoneResponse(Long id, String phoneNumber, ContactLabel label) {

    public static PhoneResponse from(ContactPhone contactPhone) {
        return new PhoneResponse(contactPhone.getId(), contactPhone.getPhoneNumber(), contactPhone.getLabel());
    }
}