package com.example.demo.user.service;

import com.example.demo.common.exception.ConflictException;
import com.example.demo.user.dto.RegisterRequest;
import com.example.demo.user.dto.RegisterResponse;
import com.example.demo.user.entity.UserEntity;
import com.example.demo.user.enums.UserRole;
import com.example.demo.user.repository.UserRepository;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    public RegisterResponse register(RegisterRequest request){
        if(userRepository.existsByEmail(request.email())){
            throw new ConflictException("bu email adresi zaten kullanılmaktadır");
        }
        UserEntity user =UserEntity.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .password(request.password())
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
}
