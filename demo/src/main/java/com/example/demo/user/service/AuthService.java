package com.example.demo.user.service;

import com.example.demo.common.exception.BadRequestException;
import com.example.demo.common.exception.ConflictException;
import com.example.demo.user.dto.LoginRequest;
import com.example.demo.user.dto.LoginResponse;
import com.example.demo.user.dto.RegisterRequest;
import com.example.demo.user.dto.RegisterResponse;
import com.example.demo.user.entity.RefreshTokenEntity;
import com.example.demo.user.entity.UserEntity;
import com.example.demo.user.enums.UserRole;
import com.example.demo.user.repository.RefreshTokenRepository;
import com.example.demo.user.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.demo.common.security.JwtService;
import org.springframework.beans.factory.annotation.Value;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${app.jwt.refresh-expiration-ms}")
    private long refreshExpiration;

    public RegisterResponse register(RegisterRequest request){
        if(userRepository.existsByEmail(request.email())){
            throw new ConflictException("bu email adresi zaten kullanılmaktadır");
        }
        UserEntity user =UserEntity.builder()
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
                savedUser.getRole()
        );
    }

    @Transactional
    public LoginResponse login(LoginRequest request){
        UserEntity user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadRequestException("Email veya şifre hatalı"));//404 de olabilir de ?? user enumeration için 400 mü olmalı
        if(!passwordEncoder.matches(request.password(), user.getPassword())){
            throw new BadRequestException("email veya Şifre hatalı");
        }
        String accessToken = jwtService.generateAccessToken(user);
        String refreshTokenString = jwtService.generateRefreshToken();

        RefreshTokenEntity refreshToken = RefreshTokenEntity.builder()
                .token(refreshTokenString)
                .user(user)
                .expiryDate(Instant.now().plusMillis(refreshExpiration))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);
        return new LoginResponse(accessToken, refreshTokenString);
    }
}
