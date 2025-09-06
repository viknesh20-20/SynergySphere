package com.synergysphere.infrastructure.persistence.mappers;

import com.synergysphere.domain.collaboration.Task;
import com.synergysphere.infrastructure.persistence.entities.TaskEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper between Task domain entity and TaskEntity JPA entity
 */
@Component
public class TaskMapper {

    public TaskEntity toEntity(Task task) {
        if (task == null) {
            return null;
        }

        TaskEntity entity = new TaskEntity(
            task.getId(),
            task.getTitle(),
            task.getDescription(),
            task.getProjectId(),
            task.getCreatedById(),
            task.getStatus(),
            task.getPriority(),
            task.getDueDate()
        );

        entity.setAssigneeId(task.getAssigneeId());
        entity.setCreatedAt(task.getCreatedAt());
        entity.setUpdatedAt(task.getUpdatedAt());
        entity.setVersion(task.getVersion());

        return entity;
    }

    public Task toDomain(TaskEntity entity) {
        if (entity == null) {
            return null;
        }

        Task task = new Task(
            entity.getTitle(),
            entity.getDescription(),
            entity.getProjectId(),
            entity.getCreatedById(),
            entity.getPriority(),
            entity.getDueDate()
        );

        // Set additional fields using reflection
        try {
            setField(task, "id", entity.getId());
            setField(task, "status", entity.getStatus());
            setField(task, "assigneeId", entity.getAssigneeId());
            setField(task, "createdAt", entity.getCreatedAt());
            setField(task, "updatedAt", entity.getUpdatedAt());
            setField(task, "version", entity.getVersion());
        } catch (Exception e) {
            throw new RuntimeException("Failed to map TaskEntity to Task domain object", e);
        }

        return task;
    }

    private void setField(Object target, String fieldName, Object value) throws Exception {
        java.lang.reflect.Field field = getFieldRecursively(target.getClass(), fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    private java.lang.reflect.Field getFieldRecursively(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        try {
            return clazz.getDeclaredField(fieldName);
        } catch (NoSuchFieldException e) {
            Class<?> superClass = clazz.getSuperclass();
            if (superClass != null) {
                return getFieldRecursively(superClass, fieldName);
            }
            throw e;
        }
    }
}
