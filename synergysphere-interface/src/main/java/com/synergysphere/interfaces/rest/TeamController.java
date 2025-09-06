package com.synergysphere.interfaces.rest;

import com.synergysphere.application.usecases.collaboration.CreateTeamUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for team management endpoints
 */
@RestController
@RequestMapping("/teams")
@Tag(name = "Teams", description = "Team management operations")
@SecurityRequirement(name = "bearerAuth")
public class TeamController {

    private final CreateTeamUseCase createTeamUseCase;

    public TeamController(CreateTeamUseCase createTeamUseCase) {
        this.createTeamUseCase = createTeamUseCase;
    }

    @PostMapping
    @Operation(summary = "Create a new team")
    public ResponseEntity<CreateTeamResponse> createTeam(
            @Valid @RequestBody CreateTeamRequest request,
            Authentication authentication) {
        
        UUID userId = (UUID) authentication.getPrincipal();
        
        CreateTeamUseCase.CreateTeamCommand command = new CreateTeamUseCase.CreateTeamCommand(
            request.name(),
            request.description(),
            userId
        );

        CreateTeamUseCase.CreateTeamResult result = createTeamUseCase.execute(command);

        CreateTeamResponse response = new CreateTeamResponse(
            result.teamId(),
            result.name(),
            result.description(),
            result.ownerId(),
            result.isActive()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Request/Response DTOs
    public record CreateTeamRequest(
        @NotBlank @Size(min = 2, max = 100) String name,
        @Size(max = 500) String description
    ) {}

    public record CreateTeamResponse(
        UUID teamId,
        String name,
        String description,
        UUID ownerId,
        boolean isActive
    ) {}
}
