package com.example.demo.user.dto;

import com.example.demo.user.enums.UserRole;

public record RegisterResponse(
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        UserRole role

) {

}
