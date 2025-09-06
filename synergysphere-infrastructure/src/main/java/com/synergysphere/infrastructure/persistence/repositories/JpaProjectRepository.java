package com.synergysphere.infrastructure.persistence.repositories;

import com.synergysphere.domain.collaboration.valueobjects.ProjectStatus;
import com.synergysphere.infrastructure.persistence.entities.ProjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * JPA Repository for ProjectEntity
 */
@Repository
public interface JpaProjectRepository extends JpaRepository<ProjectEntity, UUID> {
    
    List<ProjectEntity> findByTeamId(UUID teamId);
    
    List<ProjectEntity> findByOwnerId(UUID ownerId);
    
    List<ProjectEntity> findByStatus(ProjectStatus status);
    
    @Query("SELECT p FROM ProjectEntity p WHERE p.deadline < :now AND p.status != :completedStatus")
    List<ProjectEntity> findOverdueProjects(@Param("now") LocalDateTime now, 
                                          @Param("completedStatus") ProjectStatus completedStatus);
    
    @Query("SELECT p FROM ProjectEntity p WHERE p.teamId = :teamId AND p.status = :status")
    List<ProjectEntity> findByTeamIdAndStatus(@Param("teamId") UUID teamId, 
                                            @Param("status") ProjectStatus status);
}
