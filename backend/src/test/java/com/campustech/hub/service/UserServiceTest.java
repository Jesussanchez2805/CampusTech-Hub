package com.campustech.hub.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.campustech.hub.dto.CreateUserRequest;
import com.campustech.hub.dto.UserResponse;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.model.Role;
import com.campustech.hub.model.User;
import com.campustech.hub.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class UserServiceTest {

    @Test
    void shouldCreateUserWithEncodedPassword() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        UserService userService = new UserService(userRepository, passwordEncoder);

        CreateUserRequest request =
                new CreateUserRequest("Ana Perez", "ANA@campustech.edu", "secret123", Role.USER);

        when(userRepository.existsByEmail("ana@campustech.edu")).thenReturn(false);
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.createUser(request);

        assertEquals("Ana Perez", response.name());
        assertEquals("ana@campustech.edu", response.email());
        assertEquals(Role.USER, response.role());
    }

    @Test
    void shouldThrowBusinessRuleExceptionWhenEmailAlreadyExists() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        UserService userService = new UserService(userRepository, passwordEncoder);

        when(userRepository.existsByEmail("dup@campustech.edu")).thenReturn(true);

        CreateUserRequest request =
                new CreateUserRequest("Dup User", "dup@campustech.edu", "secret123", Role.USER);

        assertThrows(BusinessRuleException.class, () -> userService.createUser(request));
    }
}
