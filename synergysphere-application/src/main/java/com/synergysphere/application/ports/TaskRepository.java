package com.synergysphere.application.ports;

import com.synergysphere.domain.collaboration.Task;
import com.synergysphere.domain.collaboration.valueobjects.TaskStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository port for Task aggregate
 */
public interface TaskRepository {
    Task save(Task task);
    Optional<Task> findById(UUID id);
    List<Task> findByProjectId(UUID projectId);
    List<Task> findByAssigneeId(UUID assigneeId);
    List<Task> findByStatus(TaskStatus status);
    void delete(Task task);
}
