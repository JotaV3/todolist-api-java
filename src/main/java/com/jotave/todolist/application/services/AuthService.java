package com.jotave.todolist.application.services;

import com.jotave.todolist.api.dtos.request.AuthLoginRequestDTO;
import com.jotave.todolist.api.dtos.request.UserRequestDTO;
import com.jotave.todolist.api.dtos.response.AuthResponseDTO;
import com.jotave.todolist.application.exceptions.UnauthorizedException;
import com.jotave.todolist.application.exceptions.ValidationException;
import com.jotave.todolist.application.validations.AuthValidator;
import com.jotave.todolist.application.validations.ValidatorResult;
import com.jotave.todolist.infra.repositories.UserRepository;
import com.jotave.todolist.model.entities.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class AuthService {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuthValidator validator;

    @Autowired
    private JwtService jwtService;

    public AuthResponseDTO login(AuthLoginRequestDTO dto){
        boolean invalidAuthorization = !validator.checkLoginAuthorization(dto);
        if(invalidAuthorization){
            throw new UnauthorizedException("Invalid email or password.");
        }

        User user = userRepository.findByEmail(dto.email()).orElse(null);

        return toAuthResponseDTO(user);
    }

    public AuthResponseDTO register(UserRequestDTO dto){
        ValidatorResult result = validator.validateUserRegistration(dto);

        if(result.isInvalid()){
            throw new ValidationException(result.invalidFieldList());
        }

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
