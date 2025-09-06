package com.synergysphere.application.user;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.synergysphere.application.user.dto.CreateUserCommand;
import com.synergysphere.application.user.dto.UpdateUserCommand;
import com.synergysphere.application.user.dto.UserDto;
import com.synergysphere.domain.identity.User;
import com.synergysphere.domain.identity.UserRepository;
import com.synergysphere.domain.identity.UserStatus;
import com.synergysphere.infrastructure.security.PasswordEncoder;

/**
 * User Application Service
 * Orchestrates user-related use cases and coordinates between domain and infrastructure layers
 */
@Service
@Transactional
public class UserApplicationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserApplicationService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Create a new user
     */
    public UserDto createUser(CreateUserCommand command) {
        // Check if email already exists
        if (userRepository.findByEmail(command.getEmail()).isPresent()) {
            throw new IllegalArgumentException("User with email already exists: " + command.getEmail());
        }

        // Check if username already exists
        if (userRepository.findByUsername(command.getUsername()).isPresent()) {
            throw new IllegalArgumentException("User with username already exists: " + command.getUsername());
        }

        // Encode password
        String encodedPassword = passwordEncoder.encode(command.getPassword());

        // Create user domain entity
        User user = new User(
            command.getUsername(),
            command.getEmail(),
            encodedPassword,
            command.getFirstName(),
            command.getLastName()
        );

        // Set additional properties if provided
        if (command.getAvatarUrl() != null) {
            user.updateProfile(
                command.getFirstName(),
                command.getLastName(),
                command.getAvatarUrl(),
                user.getTimezone(),
                user.getPhoneNumber(),
                user.getJobTitle(),
                user.getDepartment(),
                user.getBio()
            );
        }

        // Save user
        User savedUser = userRepository.save(user);

        return mapToDto(savedUser);
    }

    /**
     * Update user profile
     */
    public UserDto updateUser(UUID userId, UpdateUserCommand command) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        // Update profile
        user.updateProfile(
            command.getFirstName(),
            command.getLastName(),
            command.getAvatarUrl(),
            command.getTimezone(),
            command.getPhoneNumber(),
            command.getJobTitle(),
            command.getDepartment(),
            command.getBio()
        );

        // Update preferences if provided
        if (command.getPreferences() != null) {
            command.getPreferences().forEach(user::updatePreference);
        }

        User savedUser = userRepository.save(user);
        return mapToDto(savedUser);
    }

    /**
     * Update user status
     */
    public UserDto updateUserStatus(UUID userId, UserStatus status) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        user.updateStatus(status);
        User savedUser = userRepository.save(user);
        return mapToDto(savedUser);
    }

    /**
     * Activate user account
     */
    public UserDto activateUser(UUID userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        user.activate();
        User savedUser = userRepository.save(user);
        return mapToDto(savedUser);
    }

    /**
     * Deactivate user account
     */
    public UserDto deactivateUser(UUID userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        user.deactivate();
        User savedUser = userRepository.save(user);
        return mapToDto(savedUser);
    }

    /**
     * Change user password
     */
    public void changePassword(UUID userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        // Verify current password
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        // Encode new password
        String encodedNewPassword = passwordEncoder.encode(newPassword);
        user.changePassword(encodedNewPassword);

        userRepository.save(user);
    }

    /**
     * Get user by ID
     */
    @Transactional(readOnly = true)
    public Optional<UserDto> getUserById(UUID userId) {
        return userRepository.findById(userId)
            .map(this::mapToDto);
    }

    /**
     * Get user by email
     */
    @Transactional(readOnly = true)
    public Optional<UserDto> getUserByEmail(String email) {
        return userRepository.findByEmail(email)
            .map(this::mapToDto);
    }

    /**
     * Get user by username
     */
    @Transactional(readOnly = true)
    public Optional<UserDto> getUserByUsername(String username) {
        return userRepository.findByUsername(username)
            .map(this::mapToDto);
    }

    /**
     * Search users by name or email
     */
    @Transactional(readOnly = true)
    public List<UserDto> searchUsers(String query, int limit) {
        return userRepository.searchByNameOrEmail(query, limit)
            .stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    /**
     * Get all active users
     */
    @Transactional(readOnly = true)
    public List<UserDto> getActiveUsers() {
        return userRepository.findByIsActiveTrue()
            .stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    /**
     * Get users by status
     */
    @Transactional(readOnly = true)
    public List<UserDto> getUsersByStatus(UserStatus status) {
        return userRepository.findByStatus(status)
            .stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    /**
     * Record login attempt
     */
    public void recordLoginAttempt(String email, boolean successful) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (successful) {
                user.recordSuccessfulLogin();
            } else {
                user.recordFailedLogin();
            }
            userRepository.save(user);
        }
    }

    /**
     * Unlock user account
     */
    public UserDto unlockUser(UUID userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        user.unlock();
        User savedUser = userRepository.save(user);
        return mapToDto(savedUser);
    }

    /**
     * Delete user (soft delete)
     */
    public void deleteUser(UUID userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        user.delete();
        userRepository.save(user);
    }

    /**
     * Map User domain entity to UserDto
     */
    private UserDto mapToDto(User user) {
        return UserDto.builder()
            .id(user.getId())
            .username(user.getUsername())
            .email(user.getEmail().getValue())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .avatarUrl(user.getAvatarUrl())
            .timezone(user.getTimezone())
            .phoneNumber(user.getPhoneNumber())
            .jobTitle(user.getJobTitle())
            .department(user.getDepartment())
            .bio(user.getBio())
            .status(user.getStatus())
            .isActive(user.isActive())
            .isEmailVerified(user.isEmailVerified())
            .isLocked(user.isLocked())
            .lastLoginAt(user.getLastLoginAt())
            .failedLoginAttempts(user.getFailedLoginAttempts())
            .preferences(user.getPreferences())
            .createdAt(user.getCreatedAt())
            .updatedAt(user.getUpdatedAt())
            .build();
    }
}
