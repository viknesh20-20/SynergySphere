package com.synergysphere.domain.collaboration.repositories;

import com.synergysphere.domain.collaboration.InvitationLink;
import com.synergysphere.domain.collaboration.TeamRole;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for InvitationLink aggregate
 */
public interface InvitationLinkRepository {
    
    /**
     * Save an invitation link
     */
    InvitationLink save(InvitationLink invitationLink);
    
    /**
     * Find invitation link by ID
     */
    Optional<InvitationLink> findById(UUID id);
    
    /**
     * Find invitation link by token
     */
    Optional<InvitationLink> findByInvitationToken(String token);
    
    /**
     * Find all invitation links for a team
     */
    List<InvitationLink> findByTeamId(UUID teamId);
    
    /**
     * Find active invitation links for a team
     */
    List<InvitationLink> findByTeamIdAndIsActive(UUID teamId, boolean isActive);
    
    /**
     * Find invitation links created by a specific user
     */
    List<InvitationLink> findByCreatedBy(UUID createdBy);
    
    /**
     * Find invitation links by team and role
     */
    List<InvitationLink> findByTeamIdAndRole(UUID teamId, TeamRole role);
    
    /**
     * Find expired invitation links that are still active
     */
    List<InvitationLink> findExpiredActiveLinks(LocalDateTime currentTime);
    
    /**
     * Find invitation links that expire before a certain date
     */
    List<InvitationLink> findByExpiresAtBeforeAndIsActive(LocalDateTime dateTime, boolean isActive);
    
    /**
     * Delete invitation link by ID
     */
    void deleteById(UUID id);
    
    /**
     * Delete all invitation links for a team
     */
    void deleteByTeamId(UUID teamId);
    
    /**
     * Count active invitation links for a team
     */
    long countByTeamIdAndIsActive(UUID teamId, boolean isActive);
    
    /**
     * Find invitation links with remaining uses
     */
    List<InvitationLink> findUsableLinks(UUID teamId, LocalDateTime currentTime);
}
