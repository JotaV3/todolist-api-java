package com.jotave.todolist.application.validations;

import com.jotave.todolist.api.dtos.request.AuthLoginRequestDTO;
import com.jotave.todolist.api.dtos.request.UserRequestDTO;
import com.jotave.todolist.infra.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AuthValidator {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Autowired
    UserRepository userRepository;

    public ValidatorResult  validateUserRegistration(UserRequestDTO dto){
        ValidatorResult result = ValidatorResult.newValidationResult();

        // check if the email exists
        if(userRepository.existsByEmail(dto.email())){
            result.addInvalidFieldToList(
                    new InvalidField("email", "E-mail already registered.")
            );
        }

        return result;
    }

    public boolean checkLoginAuthorization(AuthLoginRequestDTO dto){
        // gets the user by email and compare passwords
        return userRepository.findByEmail(dto.email())
                .stream()
                .anyMatch(user -> encoder.matches(dto.password(), user.getPassword()));
    }
}
