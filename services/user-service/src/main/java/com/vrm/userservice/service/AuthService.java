package com.vrm.userservice.service;

import com.vrm.userservice.domain.entity.AuditLog;
import com.vrm.userservice.domain.entity.User;
import com.vrm.userservice.domain.repository.AuditLogRepository;
import com.vrm.userservice.domain.repository.UserRepository;
import com.vrm.userservice.dto.AuthResponse;
import com.vrm.userservice.dto.LoginRequest;
import com.vrm.userservice.dto.RegisterRequest;
import com.vrm.userservice.dto.UserResponse;
import com.vrm.userservice.exception.DuplicateEmailException;
import com.vrm.userservice.exception.InvalidCredentialsException;
import com.vrm.userservice.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    @Value("${jwt.expiration:86400000}")
    private long jwtExpiration;

    @Transactional
    public UserResponse register(RegisterRequest request, String ipAddress) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email already registered: " + request.getEmail());
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .role(request.getRole())
                .department(request.getDepartment())
                .active(true)
                .build();

        User savedUser = userRepository.save(user);
        log.info("User registered: {} with role {}", savedUser.getEmail(), savedUser.getRole());

        auditLogRepository.save(AuditLog.builder()
                .actorId(savedUser.getId())
                .actorEmail(savedUser.getEmail())
                .action("USER_REGISTER")
                .resourceType("USER")
                .resourceId(savedUser.getId())
                .details("New user registered with role: " + savedUser.getRole())
                .ipAddress(ipAddress)
                .success(true)
                .build());

        return mapToUserResponse(savedUser);
    }

    @Transactional
    public AuthResponse login(LoginRequest request, String ipAddress) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (BadCredentialsException e) {
            log.warn("Failed login attempt for email: {}", request.getEmail());
            userRepository.findByEmail(request.getEmail()).ifPresent(user ->
                    auditLogRepository.save(AuditLog.builder()
                            .actorId(user.getId())
                            .actorEmail(user.getEmail())
                            .action("USER_LOGIN_FAILED")
                            .resourceType("AUTH")
                            .details("Invalid credentials")
                            .ipAddress(ipAddress)
                            .success(false)
                            .build()));
            throw new InvalidCredentialsException("Invalid email or password");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));

        // Update last login
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), user.getRole().name());

        auditLogRepository.save(AuditLog.builder()
                .actorId(user.getId())
                .actorEmail(user.getEmail())
                .action("USER_LOGIN")
                .resourceType("AUTH")
                .details("Successful login")
                .ipAddress(ipAddress)
                .success(true)
                .build());

        log.info("User logged in: {}", user.getEmail());

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtExpiration / 1000)
                .userId(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .build();
    }

    public boolean validateToken(String token) {
        return jwtTokenProvider.validateToken(token);
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .active(user.isActive())
                .department(user.getDepartment())
                .lastLogin(user.getLastLogin())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
