package com.synergysphere.application.usecases.collaboration;

import com.synergysphere.application.ports.TaskRepository;
import com.synergysphere.application.ports.ProjectRepository;
import com.synergysphere.domain.collaboration.Task;
import com.synergysphere.domain.collaboration.Project;
import com.synergysphere.domain.collaboration.valueobjects.TaskPriority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Use case for creating a task
 */
@Service
@Transactional
public class CreateTaskUseCase {
    
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;

    public CreateTaskUseCase(TaskRepository taskRepository, ProjectRepository projectRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
    }

    public CreateTaskResult execute(CreateTaskCommand command) {
        // Verify project exists
        Project project = projectRepository.findById(command.projectId())
            .orElseThrow(() -> new IllegalArgumentException("Project not found: " + command.projectId()));

        // Create task
        Task task = new Task(
            command.title(),
            command.description(),
            command.projectId(),
            command.createdById(),
            command.priority(),
            command.dueDate()
        );

        // Save task
        Task savedTask = taskRepository.save(task);

        return new CreateTaskResult(
            savedTask.getId(),
            savedTask.getTitle(),
            savedTask.getDescription(),
            savedTask.getProjectId(),
            savedTask.getCreatedById(),
            savedTask.getStatus(),
            savedTask.getPriority(),
            savedTask.getDueDate()
        );
    }

    public record CreateTaskCommand(
        String title,
        String description,
        UUID projectId,
        UUID createdById,
        TaskPriority priority,
        LocalDateTime dueDate
    ) {}

    public record CreateTaskResult(
        UUID taskId,
        String title,
        String description,
        UUID projectId,
        UUID createdById,
        com.synergysphere.domain.collaboration.valueobjects.TaskStatus status,
        TaskPriority priority,
        LocalDateTime dueDate
    ) {}
}
