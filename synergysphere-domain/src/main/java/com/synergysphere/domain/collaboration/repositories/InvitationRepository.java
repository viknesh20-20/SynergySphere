package com.synergysphere.domain.collaboration.repositories;

import com.synergysphere.domain.collaboration.Invitation;
import com.synergysphere.domain.collaboration.valueobjects.InvitationStatus;
import com.synergysphere.domain.identity.valueobjects.Email;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Invitation aggregate
 */
public interface InvitationRepository {
    
    /**
     * Save an invitation
     */
    Invitation save(Invitation invitation);
    
    /**
     * Find invitation by ID
     */
    Optional<Invitation> findById(UUID id);
    
    /**
     * Find invitation by token
     */
    Optional<Invitation> findByInvitationToken(String token);
    
    /**
     * Find all invitations for a team
     */
    List<Invitation> findByTeamId(UUID teamId);
    
    /**
     * Find invitations by invitee email
     */
    List<Invitation> findByInviteeEmail(Email email);
    
    /**
     * Find pending invitations for an email
     */
    List<Invitation> findPendingInvitationsByEmail(Email email);
    
    /**
     * Find invitations by status
     */
    List<Invitation> findByStatus(InvitationStatus status);
    
    /**
     * Find invitations by team and status
     */
    List<Invitation> findByTeamIdAndStatus(UUID teamId, InvitationStatus status);
    
    /**
     * Find expired invitations that are still pending
     */
    List<Invitation> findExpiredPendingInvitations(LocalDateTime currentTime);
    
    /**
     * Check if an invitation exists for email and team
     */
    boolean existsByInviteeEmailAndTeamIdAndStatus(Email email, UUID teamId, InvitationStatus status);
    
    /**
     * Delete invitation by ID
     */
    void deleteById(UUID id);
    
    /**
     * Delete all invitations for a team
     */
    void deleteByTeamId(UUID teamId);
    
    /**
     * Count invitations by team and status
     */
    long countByTeamIdAndStatus(UUID teamId, InvitationStatus status);
    
    /**
     * Find invitations created by a specific user
     */
    List<Invitation> findByInviterUserId(UUID inviterUserId);
    
    /**
     * Find invitations that expire before a certain date
     */
    List<Invitation> findByExpiresAtBeforeAndStatus(LocalDateTime dateTime, InvitationStatus status);
}
