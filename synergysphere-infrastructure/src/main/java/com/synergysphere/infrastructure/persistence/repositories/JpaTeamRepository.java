package com.synergysphere.infrastructure.persistence.repositories;

import com.synergysphere.infrastructure.persistence.entities.TeamEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * JPA Repository for TeamEntity
 */
@Repository
public interface JpaTeamRepository extends JpaRepository<TeamEntity, UUID> {
    
    List<TeamEntity> findByOwnerId(UUID ownerId);
    
    @Query("SELECT t FROM TeamEntity t JOIN t.members m WHERE m.userId = :userId")
    List<TeamEntity> findByMemberUserId(@Param("userId") UUID userId);
    
    @Query("SELECT t FROM TeamEntity t JOIN FETCH t.members WHERE t.id = :id")
    Optional<TeamEntity> findByIdWithMembers(@Param("id") UUID id);
    
    @Query("SELECT t FROM TeamEntity t WHERE t.isActive = true")
    List<TeamEntity> findAllActive();
}
