package com.synergysphere.domain.identity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * User Repository interface for domain layer
 * Defines the contract for user persistence operations
 */
public interface UserRepository {
    
    /**
     * Save a user entity
     */
    User save(User user);
    
    /**
     * Find user by ID
     */
    Optional<User> findById(UUID id);
    
    /**
     * Find user by email
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Find user by username
     */
    Optional<User> findByUsername(String username);
    
    /**
     * Find all active users
     */
    List<User> findByIsActiveTrue();
    
    /**
     * Find users by status
     */
    List<User> findByStatus(UserStatus status);
    
    /**
     * Search users by name or email
     */
    List<User> searchByNameOrEmail(String query, int limit);
    
    /**
     * Find users by IDs
     */
    List<User> findByIdIn(List<UUID> ids);
    
    /**
     * Check if email exists
     */
    boolean existsByEmail(String email);
    
    /**
     * Check if username exists
     */
    boolean existsByUsername(String username);
    
    /**
     * Delete user by ID
     */
    void deleteById(UUID id);
    
    /**
     * Count total users
     */
    long count();
    
    /**
     * Count active users
     */
    long countByIsActiveTrue();
    
    /**
     * Find users created after a specific date
     */
    List<User> findUsersCreatedAfter(java.time.LocalDateTime date);
    
    /**
     * Find users by department
     */
    List<User> findByDepartment(String department);
    
    /**
     * Find users by job title
     */
    List<User> findByJobTitle(String jobTitle);
}
