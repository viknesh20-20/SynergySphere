package com.synergysphere.infrastructure.persistence.mappers;

import com.synergysphere.domain.collaboration.Project;
import com.synergysphere.infrastructure.persistence.entities.ProjectEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper between Project domain entity and ProjectEntity JPA entity
 */
@Component
public class ProjectMapper {

    public ProjectEntity toEntity(Project project) {
        if (project == null) {
            return null;
        }

        ProjectEntity entity = new ProjectEntity(
            project.getId(),
            project.getName(),
            project.getDescription(),
            project.getTeamId(),
            project.getOwnerId(),
            project.getStatus(),
            project.getStartDate(),
            project.getDeadline()
        );

        entity.setEndDate(project.getEndDate());
        entity.setCreatedAt(project.getCreatedAt());
        entity.setUpdatedAt(project.getUpdatedAt());
        entity.setVersion(project.getVersion());

        return entity;
    }

    public Project toDomain(ProjectEntity entity) {
        if (entity == null) {
            return null;
        }

        Project project = new Project(
            entity.getName(),
            entity.getDescription(),
            entity.getTeamId(),
            entity.getOwnerId(),
            entity.getDeadline()
        );

        // Set additional fields using reflection or setters if available
        try {
            // Use reflection to set private fields
            setField(project, "id", entity.getId());
            setField(project, "status", entity.getStatus());
            setField(project, "startDate", entity.getStartDate());
            setField(project, "endDate", entity.getEndDate());
            setField(project, "createdAt", entity.getCreatedAt());
            setField(project, "updatedAt", entity.getUpdatedAt());
            setField(project, "version", entity.getVersion());
        } catch (Exception e) {
            throw new RuntimeException("Failed to map ProjectEntity to Project domain object", e);
        }

        return project;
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
