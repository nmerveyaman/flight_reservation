package com.example.demo.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "email boş bırakılmamalıdır")
                @Email(message = "geçerli bir email giriniz")
                String email,
        @NotBlank(message = "şifre boş bırakılmamalıdır") String password) {}
