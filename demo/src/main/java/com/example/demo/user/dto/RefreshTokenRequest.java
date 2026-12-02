package com.example.demo.user.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(
        @NotBlank(message = "refresh token boş olamaz") String refreshToken) {}
