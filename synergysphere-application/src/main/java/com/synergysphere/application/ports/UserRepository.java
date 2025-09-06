package com.synergysphere.application.ports;

import com.synergysphere.domain.identity.User;
import com.synergysphere.domain.identity.valueobjects.Email;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository port for User aggregate
 */
public interface UserRepository {
    User save(User user);
    Optional<User> findById(UUID id);
    Optional<User> findByEmail(Email email);
    boolean existsByEmail(Email email);
    void delete(User user);
}
