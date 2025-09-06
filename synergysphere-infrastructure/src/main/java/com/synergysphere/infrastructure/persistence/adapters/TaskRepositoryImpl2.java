package com.synergysphere.infrastructure.persistence.adapters;

import com.synergysphere.application.ports.TaskRepository;
import com.synergysphere.domain.collaboration.Task;
import com.synergysphere.infrastructure.persistence.repositories.JpaTaskRepository;
import com.synergysphere.infrastructure.persistence.mappers.TaskMapper;
import com.synergysphere.infrastructure.persistence.entities.TaskEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class TaskRepositoryImpl2 implements TaskRepository {

    private final JpaTaskRepository jpaTaskRepository;
    private final TaskMapper taskMapper;

    public TaskRepositoryImpl2(JpaTaskRepository jpaTaskRepository, TaskMapper taskMapper) {
        this.jpaTaskRepository = jpaTaskRepository;
        this.taskMapper = taskMapper;
    }

    @Override
    public Task save(Task task) {
        TaskEntity entity = taskMapper.toEntity(task);
        TaskEntity savedEntity = jpaTaskRepository.save(entity);
        return taskMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Task> findById(UUID id) {
        return jpaTaskRepository.findById(id)
            .map(taskMapper::toDomain);
    }

    @Override
    public List<Task> findByProjectId(UUID projectId) {
        return jpaTaskRepository.findByProjectId(projectId).stream()
            .map(taskMapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Task> findByAssigneeId(UUID assigneeId) {
        return jpaTaskRepository.findByAssigneeId(assigneeId).stream()
            .map(taskMapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Task> findByStatus(com.synergysphere.domain.collaboration.valueobjects.TaskStatus status) {
        return jpaTaskRepository.findByStatus(status).stream()
            .map(taskMapper::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public void delete(Task task) {
        if (task.getId() != null) {
            jpaTaskRepository.deleteById(task.getId());
        }
    }
}
