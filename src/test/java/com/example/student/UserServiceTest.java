package com.example.student;

import com.example.student.dto.user.UserRequest;
import com.example.student.dto.user.UserResponse;
import com.example.student.exception.EmailAlreadyExistsException;
import com.example.student.mapper.UserMapperImpl;
import com.example.student.model.Role;
import com.example.student.model.User;
import com.example.student.repository.UserRepository;
import com.example.student.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Модульные тесты UserServiceImpl.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userRepository, new UserMapperImpl(), passwordEncoder);
    }

    @Test
    void saveStoresHashInsteadOfPassword() {
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret")).thenReturn("HASH");
        // save "присваивает" id, как это сделала бы база
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(7L);
            return u;
        });

        UserResponse result = userService.save(new UserRequest("new@example.com", "secret", Set.of(Role.TEACHER)));

        assertEquals("new@example.com", result.getEmail());
        verify(userRepository).save(argThat(u -> u.getPassword().equals("HASH")));
    }

    @Test
    void saveRejectsDuplicateEmail() {
        when(userRepository.existsByEmail("admin@example.com")).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class,
                () -> userService.save(new UserRequest("admin@example.com", "x", Set.of(Role.ADMIN))));
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerReturnsFalseForDuplicateEmail() {
        when(userRepository.existsByEmail("admin@example.com")).thenReturn(true);

        assertFalse(userService.register(new UserRequest("admin@example.com", "x", Set.of())));
    }
}
