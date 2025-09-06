package com.synergysphere.interfaces.rest;

import com.synergysphere.application.usecases.identity.AuthenticateUserUseCase;
import com.synergysphere.application.usecases.identity.RegisterUserUseCase;
import com.synergysphere.infrastructure.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for authentication endpoints
 */
@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "User authentication and registration")
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final AuthenticateUserUseCase authenticateUserUseCase;
    private final JwtService jwtService;

    public AuthController(RegisterUserUseCase registerUserUseCase, 
                         AuthenticateUserUseCase authenticateUserUseCase,
                         JwtService jwtService) {
        this.registerUserUseCase = registerUserUseCase;
        this.authenticateUserUseCase = authenticateUserUseCase;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        try {
            RegisterUserUseCase.RegisterUserCommand command = new RegisterUserUseCase.RegisterUserCommand(
                request.firstName(),
                request.lastName(),
                request.email(),
                request.password()
            );

            RegisterUserUseCase.RegisterUserResult result = registerUserUseCase.execute(command);

            RegisterResponse response = new RegisterResponse(
                result.userId(),
                result.email(),
                result.fullName(),
                "User registered successfully"
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user and get tokens")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthenticateUserUseCase.AuthenticationCommand command = 
            new AuthenticateUserUseCase.AuthenticationCommand(request.email(), request.password());

        Optional<AuthenticateUserUseCase.AuthenticationResult> result = authenticateUserUseCase.execute(command);

        if (result.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        AuthenticateUserUseCase.AuthenticationResult authResult = result.get();

        String accessToken = jwtService.generateAccessToken(
            authResult.userId(),
            authResult.email(),
            authResult.roles()
        );

        String refreshToken = jwtService.generateRefreshToken(authResult.userId());

        LoginResponse response = new LoginResponse(
            accessToken,
            refreshToken,
            authResult.userId(),
            authResult.email(),
            authResult.fullName(),
            authResult.roles()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token")
    public ResponseEntity<RefreshResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        JwtService.TokenValidationResult validationResult = jwtService.validateToken(request.refreshToken());

        if (!validationResult.isValid() || !"refresh".equals(validationResult.tokenType())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // In a real implementation, you'd fetch user details from the database
        String newAccessToken = jwtService.generateAccessToken(
            validationResult.userId(),
            validationResult.email(),
            validationResult.roles()
        );

        RefreshResponse response = new RefreshResponse(newAccessToken);
        return ResponseEntity.ok(response);
    }

    // Request/Response DTOs
    public record RegisterRequest(
        @NotBlank @Size(min = 2, max = 50) String firstName,
        @NotBlank @Size(min = 2, max = 50) String lastName,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 128) String password
    ) {}

    public record RegisterResponse(
        UUID userId,
        String email,
        String fullName,
        String message
    ) {}

    public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password
    ) {}

    public record LoginResponse(
        String accessToken,
        String refreshToken,
        UUID userId,
        String email,
        String fullName,
        java.util.Set<String> roles
    ) {}

    public record RefreshRequest(
        @NotBlank String refreshToken
    ) {}

    public record RefreshResponse(
        String accessToken
    ) {}
}
