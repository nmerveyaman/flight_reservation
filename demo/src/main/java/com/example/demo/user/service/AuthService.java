package com.example.demo.user.service;

import com.example.demo.common.exception.BadRequestException;
import com.example.demo.common.exception.ConflictException;
import com.example.demo.common.security.JwtService;
import com.example.demo.user.dto.*;
import com.example.demo.user.entity.RefreshTokenEntity;
import com.example.demo.user.entity.UserEntity;
import com.example.demo.user.enums.UserRole;
import com.example.demo.user.repository.RefreshTokenRepository;
import com.example.demo.user.repository.UserRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${app.jwt.refresh-expiration-ms}")
    private long refreshExpiration;

    public RegisterResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("bu email adresi zaten kullanılmaktadır");
        }
        UserEntity user =
                UserEntity.builder()
                        .firstName(request.firstName())
                        .lastName(request.lastName())
                        .email(request.email())
                        .password(passwordEncoder.encode(request.password()))
                        .phoneNumber(request.phoneNumber())
                        .role(UserRole.PASSENGER)
                        .emailNotification(request.emailNotification())
                        .smsNotification(request.smsNotification())
                        .build();
        UserEntity savedUser = userRepository.save(user);

        return new RegisterResponse(
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getPhoneNumber(),
                savedUser.getEmail(),
                savedUser.getRole());
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        UserEntity user =
                userRepository
                        .findByEmail(request.email())
                        .orElseThrow(
                                () ->
                                        new BadRequestException(
                                                "Email veya şifre hatalı")); // 404 de olabilir de
        // ?? user enumeration
        // için 400 mü olmalı
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadRequestException("email veya Şifre hatalı");
        }
        String accessToken = jwtService.generateAccessToken(user);
        String refreshTokenString = jwtService.generateRefreshToken();

        RefreshTokenEntity refreshToken =
                RefreshTokenEntity.builder()
                        .token(refreshTokenString)
                        .user(user)
                        .expiryDate(Instant.now().plusMillis(refreshExpiration))
                        .revoked(false)
                        .build();
        refreshTokenRepository.save(refreshToken);
        return new LoginResponse(accessToken, refreshTokenString);
    }

    @Transactional
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        RefreshTokenEntity storedToken =
                refreshTokenRepository
                        .findByToken(request.refreshToken())
                        .orElseThrow(() -> new BadRequestException("Geçersiz refresh token"));

        if (storedToken.isRevoked() || storedToken.getExpiryDate().isBefore(Instant.now())) {
            throw new BadRequestException("Refresh token süresi dolmuş veya iptal edilmiş");
        }

        UserEntity user = storedToken.getUser();
        String newAccessToken = jwtService.generateAccessToken(user);

        return new LoginResponse(newAccessToken, storedToken.getToken());
    }

    @Transactional
    public void logout(RefreshTokenRequest request) {
        RefreshTokenEntity storedToken =
                refreshTokenRepository
                        .findByToken(request.refreshToken())
                        .orElseThrow(() -> new BadRequestException("Geçersiz refresh token"));

        storedToken.setRevoked(true);
        refreshTokenRepository.save(storedToken);
    }
}
