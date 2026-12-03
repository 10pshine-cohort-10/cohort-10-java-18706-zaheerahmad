package com.example.Contact.Management.System.Backend.dto;


import com.example.Contact.Management.System.Backend.entity.User;

public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhoneNumber());
    }
}
