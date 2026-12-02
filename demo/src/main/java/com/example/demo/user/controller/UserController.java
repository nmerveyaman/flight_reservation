package com.example.demo.user.controller;

import com.example.demo.user.dto.RegisterResponse;
import com.example.demo.user.entity.UserEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    @GetMapping("/me")
    public ResponseEntity<RegisterResponse> getCurrentUser(
            @AuthenticationPrincipal UserEntity currentUser) {
        return ResponseEntity.ok(
                new RegisterResponse(
                        currentUser.getFirstName(),
                        currentUser.getLastName(),
                        currentUser.getPhoneNumber(),
                        currentUser.getEmail(),
                        currentUser.getRole()));
    }
}
