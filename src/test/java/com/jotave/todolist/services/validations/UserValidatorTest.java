package com.jotave.todolist.services.validations;

import com.jotave.todolist.api.dtos.request.AuthLoginRequestDTO;
import com.jotave.todolist.api.dtos.request.UserRequestDTO;
import com.jotave.todolist.application.validations.AuthValidator;
import com.jotave.todolist.infra.repositories.UserRepository;
import com.jotave.todolist.model.entities.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserValidatorTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthValidator validator;

    @Test
    public void shouldAllowRegistrationWhenEmailIsNotRegistered() {
        UserRequestDTO dto = createUserRequestDTO();
        when(userRepository.existsByEmail(dto.email())).thenReturn(false);

        var result = validator.validateUserRegistration(dto);

        assertFalse(result.isInvalid());
    }

    @Test
    public void shouldRejectRegistrationWhenEmailIsAlreadyRegistered() {
        UserRequestDTO dto = createUserRequestDTO();
        when(userRepository.existsByEmail(dto.email())).thenReturn(true);

        var result = validator.validateUserRegistration(dto);

        assertTrue(result.isInvalid());
        assertTrue(result.invalidFieldList().stream()
                .anyMatch(field -> field.name().equals("email")));
    }

    @Test
    public void shouldAuthorizeLoginWhenPasswordMatches() {
        String password = "password123";
        User user = createUserWithPassword(password);
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        boolean authorized = validator.checkLoginAuthorization(
                new AuthLoginRequestDTO("user@example.com", password)
        );

        assertTrue(authorized);
    }

    @Test
    public void shouldRejectLoginWhenPasswordDoesNotMatch() {
        User user = createUserWithPassword("password123");
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        boolean authorized = validator.checkLoginAuthorization(
                new AuthLoginRequestDTO("user@example.com", "wrongpass")
        );

        assertFalse(authorized);
    }

    @Test
    public void shouldRejectLoginWhenUserDoesNotExist() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.empty());

        boolean authorized = validator.checkLoginAuthorization(
                new AuthLoginRequestDTO("user@example.com", "password123")
        );

        assertFalse(authorized);
    }

    private UserRequestDTO createUserRequestDTO() {
        return new UserRequestDTO("User", "user@example.com", "password123");
    }

    private User createUserWithPassword(String password) {
        User user = new User();
        user.setPassword(new BCryptPasswordEncoder().encode(password));
        return user;
    }
}
