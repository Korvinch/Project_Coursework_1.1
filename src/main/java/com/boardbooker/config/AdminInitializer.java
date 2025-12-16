package com.boardbooker.config;

import com.boardbooker.model.Role;
import com.boardbooker.model.User;
import com.boardbooker.repository.RoleRepository;
import com.boardbooker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
@Order(2)
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.phone:+375291234567}")
    private String adminPhone;

    @Value("${admin.password:admin}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        initializeAdmin();
    }

    private void initializeAdmin() {
        if (userRepository.existsByPhoneNumber(adminPhone)) {
            log.debug("Администратор уже существует");
            return;
        }

        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseThrow(() -> new RuntimeException(
                        "Роль ADMIN не найдена. Убедитесь, что RoleInitializer выполнился первым."));

        User admin = User.builder()
                .phoneNumber(adminPhone)
                .passwordHash(passwordEncoder.encode(adminPassword))
                .fullName("Администратор")
                .birthDate(LocalDate.of(1990, 1, 1))
                .role(adminRole)
                .createdAt(OffsetDateTime.now())
                .build();

        userRepository.save(admin);
        log.info("Администратор создан. Телефон: {}", adminPhone);
    }
}