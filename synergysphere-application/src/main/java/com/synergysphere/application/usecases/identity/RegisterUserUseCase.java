package com.synergysphere.application.usecases.identity;

import com.synergysphere.application.ports.UserRepository;
import com.synergysphere.domain.identity.User;
import com.synergysphere.domain.identity.valueobjects.Email;
import com.synergysphere.domain.identity.valueobjects.Password;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use case for user registration
 */
@Service
@Transactional
public class RegisterUserUseCase {
    
    private final UserRepository userRepository;

    public RegisterUserUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public RegisterUserResult execute(RegisterUserCommand command) {
        // Validate email is not already taken
        Email email = new Email(command.email());
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists: " + command.email());
        }

        // Create password value object
        Password password = new Password(command.password());

        // Create user
        User user = new User(
            command.firstName(),
            command.lastName(),
            email,
            password
        );

        // Save user
        User savedUser = userRepository.save(user);

        return new RegisterUserResult(
            savedUser.getId(),
            savedUser.getEmail().getValue(),
            savedUser.getFullName(),
            savedUser.isActive()
        );
    }

    public record RegisterUserCommand(
        String firstName,
        String lastName,
        String email,
        String password
    ) {}

    public record RegisterUserResult(
        java.util.UUID userId,
        String email,
        String fullName,
        boolean isActive
    ) {}
}
