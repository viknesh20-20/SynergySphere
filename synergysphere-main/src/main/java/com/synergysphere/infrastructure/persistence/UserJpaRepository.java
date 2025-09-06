package com.synergysphere.infrastructure.persistence;

import com.synergysphere.domain.identity.User;
import com.synergysphere.domain.identity.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * JPA Repository for User entity
 * Extends Spring Data JPA repository with custom query methods
 */
@Repository
public interface UserJpaRepository extends JpaRepository<User, UUID> {
    
    /**
     * Find user by email (case-insensitive)
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.email) = LOWER(:email) AND u.isDeleted = false")
    Optional<User> findByEmailIgnoreCase(@Param("email") String email);
    
    /**
     * Find user by username (case-insensitive)
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.username) = LOWER(:username) AND u.isDeleted = false")
    Optional<User> findByUsernameIgnoreCase(@Param("username") String username);
    
    /**
     * Find all active users
     */
    @Query("SELECT u FROM User u WHERE u.isActive = true AND u.isDeleted = false ORDER BY u.firstName, u.lastName")
    List<User> findByIsActiveTrue();
    
    /**
     * Find users by status
     */
    @Query("SELECT u FROM User u WHERE u.status = :status AND u.isDeleted = false ORDER BY u.firstName, u.lastName")
    List<User> findByStatus(@Param("status") UserStatus status);
    
    /**
     * Search users by name or email with limit
     */
    @Query("""
        SELECT u FROM User u 
        WHERE u.isDeleted = false 
        AND (
            LOWER(CONCAT(u.firstName, ' ', u.lastName)) LIKE LOWER(CONCAT('%', :query, '%'))
            OR LOWER(u.email) LIKE LOWER(CONCAT('%', :query, '%'))
            OR LOWER(u.username) LIKE LOWER(CONCAT('%', :query, '%'))
        )
        ORDER BY u.firstName, u.lastName
        """)
    List<User> searchByNameOrEmail(@Param("query") String query);
    
    /**
     * Find users by IDs
     */
    @Query("SELECT u FROM User u WHERE u.id IN :ids AND u.isDeleted = false")
    List<User> findByIdIn(@Param("ids") List<UUID> ids);
    
    /**
     * Check if email exists (case-insensitive)
     */
    @Query("SELECT COUNT(u) > 0 FROM User u WHERE LOWER(u.email) = LOWER(:email) AND u.isDeleted = false")
    boolean existsByEmailIgnoreCase(@Param("email") String email);
    
    /**
     * Check if username exists (case-insensitive)
     */
    @Query("SELECT COUNT(u) > 0 FROM User u WHERE LOWER(u.username) = LOWER(:username) AND u.isDeleted = false")
    boolean existsByUsernameIgnoreCase(@Param("username") String username);
    
    /**
     * Count active users
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.isActive = true AND u.isDeleted = false")
    long countByIsActiveTrue();
    
    /**
     * Find users created after a specific date
     */
    @Query("SELECT u FROM User u WHERE u.createdAt > :date AND u.isDeleted = false ORDER BY u.createdAt DESC")
    List<User> findUsersCreatedAfter(@Param("date") LocalDateTime date);
    
    /**
     * Find users by department
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.department) = LOWER(:department) AND u.isDeleted = false ORDER BY u.firstName, u.lastName")
    List<User> findByDepartmentIgnoreCase(@Param("department") String department);
    
    /**
     * Find users by job title
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.jobTitle) = LOWER(:jobTitle) AND u.isDeleted = false ORDER BY u.firstName, u.lastName")
    List<User> findByJobTitleIgnoreCase(@Param("jobTitle") String jobTitle);
    
    /**
     * Find users with failed login attempts above threshold
     */
    @Query("SELECT u FROM User u WHERE u.failedLoginAttempts >= :threshold AND u.isDeleted = false")
    List<User> findUsersWithFailedLoginAttempts(@Param("threshold") int threshold);
    
    /**
     * Find locked users
     */
    @Query("SELECT u FROM User u WHERE u.isLocked = true AND u.isDeleted = false")
    List<User> findLockedUsers();
    
    /**
     * Find users by email verification status
     */
    @Query("SELECT u FROM User u WHERE u.isEmailVerified = :verified AND u.isDeleted = false")
    List<User> findByEmailVerificationStatus(@Param("verified") boolean verified);
    
    /**
     * Find users who haven't logged in since a specific date
     */
    @Query("SELECT u FROM User u WHERE (u.lastLoginAt IS NULL OR u.lastLoginAt < :date) AND u.isDeleted = false")
    List<User> findUsersNotLoggedInSince(@Param("date") LocalDateTime date);
    
    /**
     * Find online users
     */
    @Query("SELECT u FROM User u WHERE u.status = 'ONLINE' AND u.isActive = true AND u.isDeleted = false")
    List<User> findOnlineUsers();
    
    /**
     * Count users by status
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.status = :status AND u.isDeleted = false")
    long countByStatus(@Param("status") UserStatus status);
    
    /**
     * Find users with specific preference
     */
    @Query("SELECT u FROM User u WHERE JSON_EXTRACT(u.preferences, :key) = :value AND u.isDeleted = false")
    List<User> findByPreference(@Param("key") String key, @Param("value") String value);
}
