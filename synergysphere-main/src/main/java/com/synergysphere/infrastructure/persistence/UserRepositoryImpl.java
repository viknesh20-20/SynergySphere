package com.synergysphere.infrastructure.persistence;

import com.synergysphere.domain.identity.User;
import com.synergysphere.domain.identity.UserRepository;
import com.synergysphere.domain.identity.UserStatus;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of UserRepository using Spring Data JPA
 * Bridges domain repository interface with JPA repository
 */
@Repository
public class UserRepositoryImpl implements UserRepository {

    private final UserJpaRepository jpaRepository;

    public UserRepositoryImpl(UserJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public User save(User user) {
        return jpaRepository.save(user);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return jpaRepository.findById(id)
            .filter(user -> !user.isDeleted());
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jpaRepository.findByEmailIgnoreCase(email);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return jpaRepository.findByUsernameIgnoreCase(username);
    }

    @Override
    public List<User> findByIsActiveTrue() {
        return jpaRepository.findByIsActiveTrue();
    }

    @Override
    public List<User> findByStatus(UserStatus status) {
        return jpaRepository.findByStatus(status);
    }

    @Override
    public List<User> searchByNameOrEmail(String query, int limit) {
        List<User> results = jpaRepository.searchByNameOrEmail(query);
        return results.size() > limit ? results.subList(0, limit) : results;
    }

    @Override
    public List<User> findByIdIn(List<UUID> ids) {
        return jpaRepository.findByIdIn(ids);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmailIgnoreCase(email);
    }

    @Override
    public boolean existsByUsername(String username) {
        return jpaRepository.existsByUsernameIgnoreCase(username);
    }

    @Override
    public void deleteById(UUID id) {
        // Soft delete - mark as deleted instead of physical deletion
        jpaRepository.findById(id).ifPresent(user -> {
            user.delete();
            jpaRepository.save(user);
        });
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }

    @Override
    public long countByIsActiveTrue() {
        return jpaRepository.countByIsActiveTrue();
    }

    @Override
    public List<User> findUsersCreatedAfter(LocalDateTime date) {
        return jpaRepository.findUsersCreatedAfter(date);
    }

    @Override
    public List<User> findByDepartment(String department) {
        return jpaRepository.findByDepartmentIgnoreCase(department);
    }

    @Override
    public List<User> findByJobTitle(String jobTitle) {
        return jpaRepository.findByJobTitleIgnoreCase(jobTitle);
    }

    // Additional methods specific to infrastructure layer
    public List<User> findUsersWithFailedLoginAttempts(int threshold) {
        return jpaRepository.findUsersWithFailedLoginAttempts(threshold);
    }

    public List<User> findLockedUsers() {
        return jpaRepository.findLockedUsers();
    }

    public List<User> findByEmailVerificationStatus(boolean verified) {
        return jpaRepository.findByEmailVerificationStatus(verified);
    }

    public List<User> findUsersNotLoggedInSince(LocalDateTime date) {
        return jpaRepository.findUsersNotLoggedInSince(date);
    }

    public List<User> findOnlineUsers() {
        return jpaRepository.findOnlineUsers();
    }

    public long countByStatus(UserStatus status) {
        return jpaRepository.countByStatus(status);
    }

    public List<User> findByPreference(String key, String value) {
        return jpaRepository.findByPreference(key, value);
    }
}
