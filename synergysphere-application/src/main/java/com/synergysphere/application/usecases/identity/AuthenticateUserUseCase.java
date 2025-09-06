package com.synergysphere.application.usecases.identity;

import com.synergysphere.application.ports.UserRepository;
import com.synergysphere.domain.identity.User;
import com.synergysphere.domain.identity.valueobjects.Email;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Use case for user authentication
 */
@Service
@Transactional(readOnly = true)
public class AuthenticateUserUseCase {
    
    private final UserRepository userRepository;

    public AuthenticateUserUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<AuthenticationResult> execute(AuthenticationCommand command) {
        Email email = new Email(command.email());
        
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }

        User user = userOpt.get();
        
        // Check if user is active
        if (!user.isActive()) {
            throw new IllegalStateException("User account is deactivated");
        }

        // Verify password
        if (!user.getPassword().matches(command.password())) {
            return Optional.empty();
        }

        // Extract roles
        Set<String> roles = user.getRoles().stream()
            .map(role -> role.getName())
            .collect(Collectors.toSet());

        return Optional.of(new AuthenticationResult(
            user.getId(),
            user.getEmail().getValue(),
            user.getFullName(),
            roles,
            user.isEmailVerified()
        ));
    }

    public record AuthenticationCommand(
        String email,
        String password
    ) {}

    public record AuthenticationResult(
        java.util.UUID userId,
        String email,
        String fullName,
        Set<String> roles,
        boolean isEmailVerified
    ) {}
}
