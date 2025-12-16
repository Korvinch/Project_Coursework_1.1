package com.boardbooker.service;

import com.boardbooker.dto.user.UserResponse;
import com.boardbooker.exception.ResourceNotFoundException;
import com.boardbooker.model.User;
import com.boardbooker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserResponse getCurrentUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", userId));

        return UserResponse.builder()
                .userId(user.getUserId())
                .phoneNumber(user.getPhoneNumber())
                .fullName(user.getFullName())
                .birthDate(user.getBirthDate())
                .role(user.getRole().getName())
                .build();
    }

    public User getUserById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь", userId));
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> UserResponse.builder()
                        .userId(user.getUserId())
                        .phoneNumber(user.getPhoneNumber())
                        .fullName(user.getFullName())
                        .birthDate(user.getBirthDate())
                        .role(user.getRole().getName())
                        .build())
                .collect(Collectors.toList());
    }
}


