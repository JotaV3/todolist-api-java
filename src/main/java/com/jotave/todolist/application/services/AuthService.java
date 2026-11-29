package com.jotave.todolist.application.services;

import com.jotave.todolist.api.dtos.request.AuthLoginRequestDTO;
import com.jotave.todolist.api.dtos.request.UserRequestDTO;
import com.jotave.todolist.api.dtos.response.AuthResponseDTO;
import com.jotave.todolist.application.exceptions.UnauthorizedException;
import com.jotave.todolist.application.exceptions.ValidationException;
import com.jotave.todolist.application.validations.InvalidField;
import com.jotave.todolist.infra.repositories.UserRepository;
import com.jotave.todolist.model.entities.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    public AuthResponseDTO login(AuthLoginRequestDTO dto){
        // UnauthorizedException message
        String message = "Invalid email or password.";

        // check if the email exists
        User user = userRepository.findByEmail(dto.email())
                .orElseThrow(() -> new UnauthorizedException(message));

        // check if the password matches
        boolean passwordNotMatch = !encoder.matches(dto.password(), user.getPassword());
        if(passwordNotMatch){
            throw new UnauthorizedException(message);
        }

        return toAuthResponseDTO(user);
    }

    public AuthResponseDTO register(UserRequestDTO dto){
        // check if the email exists
        userRepository.findByEmail(dto.email())
                .orElseThrow(() -> new UnauthorizedException("Email already exists."));

        User user = userService.save(dto);

        return toAuthResponseDTO(user);
    }

    private AuthResponseDTO toAuthResponseDTO(User user){
        String token = jwtService.generateToken(user);
        long expiresAt = jwtService.getExpirationSeconds();

        return new AuthResponseDTO(
                token,
                "Bearer",
                expiresAt,
                user.getName()
        );
    }
}
