package com.example.demo.user.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest (

        @NotBlank(message = "Ad boş bırakılamaz")
        @Size(min=2,max=100)
        String firstName,

        @NotBlank(message = "Soyad soyad boş bırakılamaz")
        @Size(min=2 ,max=100 )
        String lastName,
        @NotBlank(message = "email boş bırakılamaz")
        @Size(min=2 ,max=100 )
        String email,

        @NotBlank(message = "telefon numarası boş bırakılamaz")
        String phoneNumber,
        @NotBlank(message = "şifre en az 5 karakter olmalıdır")
        @Size(min=5 ,max=100 )
        String password,

        boolean emailNotification,
        boolean smsNotification
){

}
