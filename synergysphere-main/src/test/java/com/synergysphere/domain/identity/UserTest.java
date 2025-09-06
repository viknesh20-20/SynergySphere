package com.synergysphere.domain.identity;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for User domain entity
 */
@DisplayName("User Domain Entity Tests")
class UserTest {

    private User user;
    private final String username = "testuser";
    private final String email = "test@example.com";
    private final String password = "password123";
    private final String firstName = "John";
    private final String lastName = "Doe";

    @BeforeEach
    void setUp() {
        user = new User(username, email, password, firstName, lastName);
    }

    @Test
    @DisplayName("Should create user with valid parameters")
    void shouldCreateUserWithValidParameters() {
        assertNotNull(user.getId());
        assertEquals(username, user.getUsername());
        assertEquals(email, user.getEmail().getValue());
        assertTrue(user.getPassword().matches(password));
        assertEquals(firstName, user.getFirstName());
        assertEquals(lastName, user.getLastName());
        assertEquals(UserStatus.OFFLINE, user.getStatus());
        assertTrue(user.isActive());
        assertFalse(user.isEmailVerified());
        assertFalse(user.isLocked());
        assertEquals(0, user.getFailedLoginAttempts());
        assertNotNull(user.getCreatedAt());
        assertNotNull(user.getUpdatedAt());
    }

    @Test
    @DisplayName("Should throw exception when creating user with null username")
    void shouldThrowExceptionWhenCreatingUserWithNullUsername() {
        assertThrows(IllegalArgumentException.class, () -> 
            new User(null, email, password, firstName, lastName));
    }

    @Test
    @DisplayName("Should throw exception when creating user with empty username")
    void shouldThrowExceptionWhenCreatingUserWithEmptyUsername() {
        assertThrows(IllegalArgumentException.class, () -> 
            new User("", email, password, firstName, lastName));
    }

    @Test
    @DisplayName("Should throw exception when creating user with null email")
    void shouldThrowExceptionWhenCreatingUserWithNullEmail() {
        assertThrows(IllegalArgumentException.class, () -> 
            new User(username, null, password, firstName, lastName));
    }

    @Test
    @DisplayName("Should throw exception when creating user with invalid email")
    void shouldThrowExceptionWhenCreatingUserWithInvalidEmail() {
        assertThrows(IllegalArgumentException.class, () -> 
            new User(username, "invalid-email", password, firstName, lastName));
    }

    @Test
    @DisplayName("Should update profile successfully")
    void shouldUpdateProfileSuccessfully() {
        String newFirstName = "Jane";
        String newLastName = "Smith";
        String avatarUrl = "https://example.com/avatar.jpg";
        String timezone = "UTC";
        String phoneNumber = "+1234567890";
        String jobTitle = "Developer";
        String department = "Engineering";
        String bio = "Software developer";

        user.updateProfile(newFirstName, newLastName, avatarUrl, timezone, phoneNumber, jobTitle, department, bio);

        assertEquals(newFirstName, user.getFirstName());
        assertEquals(newLastName, user.getLastName());
        assertEquals(avatarUrl, user.getAvatarUrl());
        assertEquals(timezone, user.getTimezone());
        assertEquals(phoneNumber, user.getPhoneNumber());
        assertEquals(jobTitle, user.getJobTitle());
        assertEquals(department, user.getDepartment());
        assertEquals(bio, user.getBio());
    }

    @Test
    @DisplayName("Should update status successfully")
    void shouldUpdateStatusSuccessfully() {
        user.updateStatus(UserStatus.ONLINE);
        assertEquals(UserStatus.ONLINE, user.getStatus());

        user.updateStatus(UserStatus.AWAY);
        assertEquals(UserStatus.AWAY, user.getStatus());

        user.updateStatus(UserStatus.BUSY);
        assertEquals(UserStatus.BUSY, user.getStatus());

        user.updateStatus(UserStatus.OFFLINE);
        assertEquals(UserStatus.OFFLINE, user.getStatus());
    }

    @Test
    @DisplayName("Should verify email successfully")
    void shouldVerifyEmailSuccessfully() {
        assertFalse(user.isEmailVerified());
        
        user.verifyEmail();
        
        assertTrue(user.isEmailVerified());
        assertNotNull(user.getEmailVerifiedAt());
    }

    @Test
    @DisplayName("Should change password successfully")
    void shouldChangePasswordSuccessfully() {
        String newPassword = "newpassword123";

        user.changePassword(newPassword);

        assertTrue(user.getPassword().matches(newPassword));
        assertNotNull(user.getPasswordChangedAt());
    }

    @Test
    @DisplayName("Should record successful login")
    void shouldRecordSuccessfulLogin() {
        user.recordSuccessfulLogin();
        
        assertNotNull(user.getLastLoginAt());
        assertEquals(0, user.getFailedLoginAttempts());
        assertFalse(user.isLocked());
    }

    @Test
    @DisplayName("Should record failed login and lock account after max attempts")
    void shouldRecordFailedLoginAndLockAccount() {
        // Record 4 failed attempts (should not lock yet)
        for (int i = 0; i < 4; i++) {
            user.recordFailedLogin();
            assertFalse(user.isLocked());
        }
        assertEquals(4, user.getFailedLoginAttempts());

        // 5th failed attempt should lock the account
        user.recordFailedLogin();
        assertTrue(user.isLocked());
        assertEquals(5, user.getFailedLoginAttempts());
        assertNotNull(user.getLockedAt());
    }

    @Test
    @DisplayName("Should unlock account successfully")
    void shouldUnlockAccountSuccessfully() {
        // Lock the account first
        for (int i = 0; i < 5; i++) {
            user.recordFailedLogin();
        }
        assertTrue(user.isLocked());

        // Unlock the account
        user.unlock();
        
        assertFalse(user.isLocked());
        assertEquals(0, user.getFailedLoginAttempts());
        assertNull(user.getLockedAt());
    }

    @Test
    @DisplayName("Should activate user successfully")
    void shouldActivateUserSuccessfully() {
        user.deactivate();
        assertFalse(user.isActive());

        user.activate();
        assertTrue(user.isActive());
    }

    @Test
    @DisplayName("Should deactivate user successfully")
    void shouldDeactivateUserSuccessfully() {
        assertTrue(user.isActive());

        user.deactivate();
        assertFalse(user.isActive());
    }

    @Test
    @DisplayName("Should update preferences successfully")
    void shouldUpdatePreferencesSuccessfully() {
        String key = "theme";
        String value = "dark";

        user.updatePreference(key, value);
        
        assertEquals(value, user.getPreferences().get(key));
    }

    @Test
    @DisplayName("Should remove preference successfully")
    void shouldRemovePreferenceSuccessfully() {
        String key = "theme";
        String value = "dark";

        user.updatePreference(key, value);
        assertEquals(value, user.getPreferences().get(key));

        user.removePreference(key);
        assertNull(user.getPreferences().get(key));
    }

    @Test
    @DisplayName("Should delete user successfully (soft delete)")
    void shouldDeleteUserSuccessfully() {
        assertFalse(user.isDeleted());

        user.delete();
        
        assertTrue(user.isDeleted());
        assertNotNull(user.getDeletedAt());
    }

    @Test
    @DisplayName("Should get full name correctly")
    void shouldGetFullNameCorrectly() {
        assertEquals("John Doe", user.getFullName());
    }

    @Test
    @DisplayName("Should check if user can login")
    void shouldCheckIfUserCanLogin() {
        assertTrue(user.canLogin());

        user.deactivate();
        assertFalse(user.canLogin());

        user.activate();
        assertTrue(user.canLogin());

        // Lock the account
        for (int i = 0; i < 5; i++) {
            user.recordFailedLogin();
        }
        assertFalse(user.canLogin());

        user.unlock();
        assertTrue(user.canLogin());

        user.delete();
        assertFalse(user.canLogin());
    }

    @Test
    @DisplayName("Should check if user is online")
    void shouldCheckIfUserIsOnline() {
        assertFalse(user.isOnline());

        user.updateStatus(UserStatus.ONLINE);
        assertTrue(user.isOnline());

        user.updateStatus(UserStatus.AWAY);
        assertFalse(user.isOnline());
    }

    @Test
    @DisplayName("Should reconstruct user from database correctly")
    void shouldReconstructUserFromDatabaseCorrectly() {
        UUID id = UUID.randomUUID();
        LocalDateTime createdAt = LocalDateTime.now().minusDays(1);
        LocalDateTime updatedAt = LocalDateTime.now();

        String passwordHash = "$2a$12$hashedpassword";
        User reconstructedUser = new User(id, username, email, passwordHash, firstName, lastName,
                                        UserStatus.ONLINE, true, true, false);

        assertEquals(id, reconstructedUser.getId());
        assertEquals(username, reconstructedUser.getUsername());
        assertEquals(email, reconstructedUser.getEmail().getValue());
        assertEquals(passwordHash, reconstructedUser.getPasswordHash());
        assertEquals(firstName, reconstructedUser.getFirstName());
        assertEquals(lastName, reconstructedUser.getLastName());
        assertEquals(UserStatus.ONLINE, reconstructedUser.getStatus());
        assertTrue(reconstructedUser.isActive());
        assertTrue(reconstructedUser.isEmailVerified());
        assertFalse(reconstructedUser.isLocked());
        assertNotNull(reconstructedUser.getCreatedAt());
        assertNotNull(reconstructedUser.getUpdatedAt());
    }
}
