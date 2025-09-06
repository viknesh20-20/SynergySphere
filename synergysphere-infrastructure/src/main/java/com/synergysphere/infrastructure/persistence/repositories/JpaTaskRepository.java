package com.synergysphere.infrastructure.persistence.repositories;

import com.synergysphere.domain.collaboration.valueobjects.TaskStatus;
import com.synergysphere.domain.collaboration.valueobjects.TaskPriority;
import com.synergysphere.infrastructure.persistence.entities.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * JPA Repository for TaskEntity
 */
@Repository
public interface JpaTaskRepository extends JpaRepository<TaskEntity, UUID> {
    
    List<TaskEntity> findByProjectId(UUID projectId);
    
    List<TaskEntity> findByAssigneeId(UUID assigneeId);
    
    List<TaskEntity> findByStatus(TaskStatus status);
    
    List<TaskEntity> findByPriority(TaskPriority priority);
    
    @Query("SELECT t FROM TaskEntity t WHERE t.dueDate < :now AND t.status != :doneStatus")
    List<TaskEntity> findOverdueTasks(@Param("now") LocalDateTime now, 
                                    @Param("doneStatus") TaskStatus doneStatus);
    
    @Query("SELECT t FROM TaskEntity t WHERE t.projectId = :projectId AND t.status = :status")
    List<TaskEntity> findByProjectIdAndStatus(@Param("projectId") UUID projectId, 
                                            @Param("status") TaskStatus status);
    
    @Query("SELECT t FROM TaskEntity t WHERE t.assigneeId = :assigneeId AND t.status = :status")
    List<TaskEntity> findByAssigneeIdAndStatus(@Param("assigneeId") UUID assigneeId, 
                                             @Param("status") TaskStatus status);
}
