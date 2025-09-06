package com.synergysphere.interfaces.rest;

import com.synergysphere.application.usecases.collaboration.CreateTaskUseCase;
import com.synergysphere.domain.collaboration.valueobjects.TaskPriority;
import com.synergysphere.domain.collaboration.valueobjects.TaskStatus;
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
 * REST controller for task management endpoints
 */
@RestController
@RequestMapping("/tasks")
@Tag(name = "Tasks", description = "Task management operations")
@SecurityRequirement(name = "bearerAuth")
public class TaskController {

    private final CreateTaskUseCase createTaskUseCase;

    public TaskController(CreateTaskUseCase createTaskUseCase) {
        this.createTaskUseCase = createTaskUseCase;
    }

    @PostMapping
    @Operation(summary = "Create a new task")
    public ResponseEntity<CreateTaskResponse> createTask(
            @Valid @RequestBody CreateTaskRequest request,
            Authentication authentication) {
        
        UUID userId = (UUID) authentication.getPrincipal();
        
        CreateTaskUseCase.CreateTaskCommand command = new CreateTaskUseCase.CreateTaskCommand(
            request.title(),
            request.description(),
            request.projectId(),
            userId,
            request.priority(),
            request.dueDate()
        );

        CreateTaskUseCase.CreateTaskResult result = createTaskUseCase.execute(command);

        CreateTaskResponse response = new CreateTaskResponse(
            result.taskId(),
            result.title(),
            result.description(),
            result.projectId(),
            result.createdById(),
            result.status(),
            result.priority(),
            result.dueDate()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Request/Response DTOs
    public record CreateTaskRequest(
        @NotBlank @Size(min = 2, max = 200) String title,
        @Size(max = 2000) String description,
        @NotNull UUID projectId,
        @NotNull TaskPriority priority,
        LocalDateTime dueDate
    ) {}

    public record CreateTaskResponse(
        UUID taskId,
        String title,
        String description,
        UUID projectId,
        UUID createdById,
        TaskStatus status,
        TaskPriority priority,
        LocalDateTime dueDate
    ) {}
}
