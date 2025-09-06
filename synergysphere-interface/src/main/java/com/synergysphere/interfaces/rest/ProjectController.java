package com.synergysphere.interfaces.rest;

import com.synergysphere.application.usecases.collaboration.CreateProjectUseCase;
import com.synergysphere.domain.collaboration.valueobjects.ProjectStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * REST controller for project management endpoints
 */
@RestController
@RequestMapping("/projects")
@Tag(name = "Projects", description = "Project management operations")
@SecurityRequirement(name = "bearerAuth")
public class ProjectController {

    private final CreateProjectUseCase createProjectUseCase;

    public ProjectController(CreateProjectUseCase createProjectUseCase) {
        this.createProjectUseCase = createProjectUseCase;
    }

    @PostMapping
    @Operation(summary = "Create a new project")
    public ResponseEntity<CreateProjectResponse> createProject(
            @Valid @RequestBody CreateProjectRequest request,
            Authentication authentication) {
        
        UUID userId = (UUID) authentication.getPrincipal();
        
        CreateProjectUseCase.CreateProjectCommand command = new CreateProjectUseCase.CreateProjectCommand(
            request.name(),
            request.description(),
            request.teamId(),
            userId,
            request.deadline()
        );

        CreateProjectUseCase.CreateProjectResult result = createProjectUseCase.execute(command);

        CreateProjectResponse response = new CreateProjectResponse(
            result.projectId(),
            result.name(),
            result.description(),
            result.teamId(),
            result.ownerId(),
            result.status(),
            result.deadline()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Request/Response DTOs
    public record CreateProjectRequest(
        @NotBlank @Size(min = 2, max = 200) String name,
        @Size(max = 1000) String description,
        @NotNull UUID teamId,
        LocalDateTime deadline
    ) {}

    public record CreateProjectResponse(
        UUID projectId,
        String name,
        String description,
        UUID teamId,
        UUID ownerId,
        ProjectStatus status,
        LocalDateTime deadline
    ) {}
}
