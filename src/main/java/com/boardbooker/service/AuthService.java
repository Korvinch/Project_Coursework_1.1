package com.boardbooker.service;

import com.boardbooker.dto.auth.AuthResponse;
import com.boardbooker.dto.auth.LoginRequest;
import com.boardbooker.dto.auth.RefreshRequest;
import com.boardbooker.dto.auth.RegisterRequest;
import com.boardbooker.dto.auth.RegisterResponse;
import com.boardbooker.exception.ConflictException;
import com.boardbooker.exception.UnauthorizedException;
import com.boardbooker.model.Role;
import com.boardbooker.model.User;
import com.boardbooker.repository.RoleRepository;
import com.boardbooker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new ConflictException("Пользователь с таким номером телефона уже существует");
        }

        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new RuntimeException("Роль USER не найдена в системе"));

        User user = User.builder()
                .phoneNumber(request.getPhoneNumber())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .birthDate(request.getBirthDate())
                .role(userRole)
                .createdAt(OffsetDateTime.now())
                .build();

        user = userRepository.save(user);

        return RegisterResponse.builder()
                .userId(user.getUserId())
                .phoneNumber(user.getPhoneNumber())
                .fullName(user.getFullName())
                .build();
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByPhoneNumber(request.getPhoneNumber())
                .orElseThrow(() -> new UnauthorizedException("Неверный номер телефона или пароль"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Неверный номер телефона или пароль");
        }

        String accessToken = jwtService.generateAccessToken(user.getUserId(), user.getRole().getName());
        String refreshToken = jwtService.generateRefreshToken(user.getUserId());
        String jti = jwtService.generateJti();

        user.setRefreshJti(jti);
        userRepository.save(user);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .accessTokenExpiresIn(3600L)
                .refreshToken(refreshToken)
                .refreshTokenExpiresIn(2592000L)
                .build();
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest request) {
        try {
            String refreshToken = request.getRefreshToken();
            UUID userId = UUID.fromString(jwtService.extractUserId(refreshToken));

            if (jwtService.isTokenExpired(refreshToken)) {
                throw new UnauthorizedException("Refresh token истек");
            }

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new UnauthorizedException("Пользователь не найден"));

            if (user.getRefreshJti() == null) {
                throw new UnauthorizedException("Refresh token был отозван");
            }

            String newAccessToken = jwtService.generateAccessToken(user.getUserId(), user.getRole().getName());
            String newRefreshToken = jwtService.generateRefreshToken(user.getUserId());
            String newJti = jwtService.generateJti();

            user.setRefreshJti(newJti);
            userRepository.save(user);

            return AuthResponse.builder()
                    .accessToken(newAccessToken)
                    .accessTokenExpiresIn(3600L)
                    .refreshToken(newRefreshToken)
                    .refreshTokenExpiresIn(2592000L)
                    .build();
        } catch (Exception e) {
            throw new UnauthorizedException("Неверный refresh token");
        }
    }

    @Transactional
    public void logout(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("Пользователь не найден"));

        user.setRefreshJti(null);
        userRepository.save(user);
    }
}


