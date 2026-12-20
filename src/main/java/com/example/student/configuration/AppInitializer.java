package com.example.student.configuration;

import com.example.student.model.Role;
import com.example.student.model.User;
import com.example.student.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * При запуске создаёт пользователей по умолчанию.
 * Студентов теперь добавляет миграция V2__insert_students.sql.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AppInitializer {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PostConstruct
    public void init() {
        createUserIfNotExists("superadmin@example.com", "superAdmin", Set.of(Role.SUPER_ADMIN));
        createUserIfNotExists("admin@example.com", "admin", Set.of(Role.ADMIN));
        createUserIfNotExists("teacher@example.com", "teacher", Set.of(Role.TEACHER));
    }

    private void createUserIfNotExists(String email, String rawPassword, Set<Role> roles) {
        if (!userRepository.existsByEmail(email)) {
            User user = new User();
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(rawPassword));
            user.setRoles(roles);
            userRepository.save(user);
            log.info("Создан пользователь {} с ролями {}", email, roles);
        }
    }
}
