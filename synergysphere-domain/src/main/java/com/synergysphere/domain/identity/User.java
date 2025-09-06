package com.synergysphere.domain.identity;

import java.net.InetAddress;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.synergysphere.domain.identity.events.UserActivatedEvent;
import com.synergysphere.domain.identity.events.UserCreatedEvent;
import com.synergysphere.domain.identity.events.UserDeactivatedEvent;
import com.synergysphere.domain.identity.valueobjects.Email;
import com.synergysphere.domain.identity.valueobjects.Password;
import com.synergysphere.domain.shared.AggregateRoot;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

/**
 * Enhanced User aggregate root for Identity & Access bounded context
 * Supports comprehensive user profile, status tracking, and security features
 */
@Entity
@Table(name = "users")
public class User extends AggregateRoot {
    // Basic information
    @Column(name = "username", unique = true, nullable = false)
    private String username;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Embedded
    private Email email;

    @Embedded
    private Password password;

    // Enhanced profile fields
    @Column(name = "display_name")
    private String displayName;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;

    @Column(name = "job_title")
    private String jobTitle; // Changed from title to jobTitle for consistency

    @Column(name = "department")
    private String department;

    @Column(name = "location")
    private String location;

    @Column(name = "timezone")
    private String timezone = "UTC";

    @Column(name = "phone_number")
    private String phoneNumber;

    // Status and activity
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private UserStatus status = UserStatus.OFFLINE;

    @Column(name = "last_active_at")
    private LocalDateTime lastActiveAt;

    @Column(name = "is_active")
    private boolean isActive;

    @Column(name = "is_email_verified")
    private boolean isEmailVerified;

    @Column(name = "is_deleted")
    private boolean isDeleted = false;
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "email_verified_at")
    private LocalDateTime emailVerifiedAt;

    @Column(name = "password_changed_at")
    private LocalDateTime passwordChangedAt;

    // Preferences stored as Map (will be serialized to JSONB)
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "preferences", columnDefinition = "jsonb")
    private Map<String, Object> preferences = new HashMap<>();

    // Security and metadata
    @Column(name = "login_count")
    private Integer loginCount = 0;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Column(name = "last_login_ip")
    private InetAddress lastLoginIp;

    @Column(name = "failed_login_attempts")
    private Integer failedLoginAttempts = 0;

    @Column(name = "locked_at")
    private LocalDateTime lockedAt;

    @Column(name = "is_locked")
    private boolean isLocked = false;

    // Roles and permissions
    private Set<Role> roles;

    // Private constructor for JPA
    private User() {
        super();
        this.roles = new HashSet<>();
        this.preferences = new HashMap<>();
        this.lastActiveAt = LocalDateTime.now();
    }

    // Constructor with username, email, password hash, first name, last name
    public User(String username, String email, String passwordHash, String firstName, String lastName) {
        super();
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("First name cannot be null or empty");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Last name cannot be null or empty");
        }
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = new Email(email);
        this.password = new Password(passwordHash);
        this.isActive = true;
        this.isEmailVerified = false;
        this.isDeleted = false;
        this.isLocked = false;
        this.roles = new HashSet<>();
        this.preferences = new HashMap<>();
        this.lastActiveAt = LocalDateTime.now();
        this.status = UserStatus.OFFLINE;
        this.failedLoginAttempts = 0;
        this.loginCount = 0;

        addDomainEvent(new UserCreatedEvent(getId(), email));
    }

    public User(String firstName, String lastName, Email email, Password password) {
        super();
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.isActive = true;
        this.isEmailVerified = false;
        this.isDeleted = false;
        this.isLocked = false;
        this.roles = new HashSet<>();
        this.preferences = new HashMap<>();
        this.lastActiveAt = LocalDateTime.now();
        this.status = UserStatus.OFFLINE;
        this.failedLoginAttempts = 0;
        this.loginCount = 0;

        addDomainEvent(new UserCreatedEvent(getId(), email.getValue()));
    }

    // Enhanced constructor with profile information
    public User(String firstName, String lastName, Email email, Password password,
                String displayName, String jobTitle, String department) {
        this(firstName, lastName, email, password);
        this.displayName = displayName;
        this.jobTitle = jobTitle;
        this.department = department;
    }

    // Constructor for reconstruction from database
    public User(UUID id, String firstName, String lastName, Email email, Password password,
                boolean isActive, boolean isEmailVerified) {
        super(id);
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.isActive = isActive;
        this.isEmailVerified = isEmailVerified;
        this.isDeleted = false;
        this.isLocked = false;
        this.roles = new HashSet<>();
        this.preferences = new HashMap<>();
        this.lastActiveAt = LocalDateTime.now();
        this.status = UserStatus.OFFLINE;
        this.failedLoginAttempts = 0;
        this.loginCount = 0;
        // Don't add domain events for reconstruction
    }

    // Constructor for reconstruction with enhanced fields
    public User(UUID id, String username, String email, String passwordHash, String firstName, String lastName,
                UserStatus status, boolean isActive, boolean isEmailVerified, boolean isLocked) {
        super(id);
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = new Email(email);
        this.password = Password.fromHash(passwordHash);
        this.status = status;
        this.isActive = isActive;
        this.isEmailVerified = isEmailVerified;
        this.isLocked = isLocked;
        this.isDeleted = false;
        this.roles = new HashSet<>();
        this.preferences = new HashMap<>();
        this.lastActiveAt = LocalDateTime.now();
        this.failedLoginAttempts = 0;
        this.loginCount = 0;
        // Don't add domain events for reconstruction
    }

    public void activate() {
        if (!isActive) {
            this.isActive = true;
            markAsUpdated();
            addDomainEvent(new UserActivatedEvent(getId()));
        }
    }

    public void deactivate() {
        if (isActive) {
            this.isActive = false;
            markAsUpdated();
            addDomainEvent(new UserDeactivatedEvent(getId()));
        }
    }

    public void verifyEmail() {
        if (!isEmailVerified) {
            this.isEmailVerified = true;
            this.emailVerifiedAt = LocalDateTime.now();
            markAsUpdated();
        }
    }

    public void changePassword(Password newPassword) {
        this.password = newPassword;
        this.passwordChangedAt = LocalDateTime.now();
        markAsUpdated();
    }

    public void changePassword(String passwordHash) {
        this.password = new Password(passwordHash);
        this.passwordChangedAt = LocalDateTime.now();
        markAsUpdated();
    }

    public void addRole(Role role) {
        this.roles.add(role);
        markAsUpdated();
    }

    public void removeRole(Role role) {
        this.roles.remove(role);
        markAsUpdated();
    }

    public boolean hasRole(String roleName) {
        return roles.stream().anyMatch(role -> role.getName().equals(roleName));
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getDisplayNameOrFullName() {
        return displayName != null && !displayName.trim().isEmpty() ? displayName : getFullName();
    }

    public boolean canLogin() {
        return isActive && !isDeleted && !isLocked;
    }

    // Enhanced business methods
    public void updateProfile(String firstName, String lastName, String avatarUrl, String timezone,
                             String phoneNumber, String jobTitle, String department, String bio) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.avatarUrl = avatarUrl;
        this.timezone = timezone;
        this.phoneNumber = phoneNumber;
        this.jobTitle = jobTitle;
        this.department = department;
        this.bio = bio;
        markAsUpdated();
    }

    public void updateProfile(String displayName, String bio, String jobTitle, String department,
                             String location, String phoneNumber) {
        this.displayName = displayName;
        this.bio = bio;
        this.jobTitle = jobTitle;
        this.department = department;
        this.location = location;
        this.phoneNumber = phoneNumber;
        markAsUpdated();
    }

    public void updateAvatar(String avatarUrl) {
        this.avatarUrl = avatarUrl;
        markAsUpdated();
    }

    public void updateTimezone(String timezone) {
        this.timezone = timezone;
        markAsUpdated();
    }

    public void updateLastLogin(InetAddress ipAddress) {
        this.lastLoginAt = LocalDateTime.now();
        this.lastLoginIp = ipAddress;
        this.loginCount++;
        this.failedLoginAttempts = 0; // Reset failed attempts on successful login
        updateStatus(UserStatus.ONLINE);
        markAsUpdated();
    }

    public void recordSuccessfulLogin() {
        this.lastLoginAt = LocalDateTime.now();
        this.loginCount++;
        this.failedLoginAttempts = 0;
        this.isLocked = false;
        this.lockedAt = null;
        updateStatus(UserStatus.ONLINE);
        markAsUpdated();
    }

    public void recordFailedLogin() {
        this.failedLoginAttempts++;
        if (this.failedLoginAttempts >= 5) {
            this.isLocked = true;
            this.lockedAt = LocalDateTime.now();
        }
        markAsUpdated();
    }

    public boolean isLocked() {
        return isLocked;
    }

    public void unlock() {
        this.isLocked = false;
        this.lockedAt = null;
        this.failedLoginAttempts = 0;
        markAsUpdated();
    }

    public void delete() {
        this.isDeleted = true;
        this.deletedAt = LocalDateTime.now();
        markAsUpdated();
    }

    public void updateStatus(UserStatus newStatus) {
        this.status = newStatus;
        this.lastActiveAt = LocalDateTime.now();
        markAsUpdated();
    }

    public void updatePreference(String key, Object value) {
        if (this.preferences == null) {
            this.preferences = new HashMap<>();
        }
        this.preferences.put(key, value);
        markAsUpdated();
    }

    public Object getPreference(String key) {
        return this.preferences != null ? this.preferences.get(key) : null;
    }

    public Object getPreference(String key, Object defaultValue) {
        Object value = getPreference(key);
        return value != null ? value : defaultValue;
    }

    public boolean isOnline() {
        return status == UserStatus.ONLINE;
    }

    public boolean isAway() {
        return status == UserStatus.AWAY;
    }

    public boolean isBusy() {
        return status == UserStatus.BUSY;
    }

    public boolean isOffline() {
        return status == UserStatus.OFFLINE;
    }

    // Getters
    public String getUsername() { return username; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public Email getEmail() { return email; }
    public Password getPassword() { return password; }
    public String getPasswordHash() { return password != null ? password.getValue() : null; }
    public boolean isActive() { return isActive; }
    public boolean isEmailVerified() { return isEmailVerified; }
    public boolean isDeleted() { return isDeleted; }
    public Set<Role> getRoles() { return new HashSet<>(roles); }

    // Enhanced getters
    public String getDisplayName() { return displayName; }
    public String getAvatarUrl() { return avatarUrl; }
    public String getBio() { return bio; }
    public String getJobTitle() { return jobTitle; }
    public String getDepartment() { return department; }
    public String getLocation() { return location; }
    public String getTimezone() { return timezone; }
    public String getPhoneNumber() { return phoneNumber; }
    public UserStatus getStatus() { return status; }
    public LocalDateTime getLastActiveAt() { return lastActiveAt; }
    public Map<String, Object> getPreferences() { return new HashMap<>(preferences); }
    public Integer getLoginCount() { return loginCount; }
    public LocalDateTime getLastLoginAt() { return lastLoginAt; }
    public InetAddress getLastLoginIp() { return lastLoginIp; }
    public Integer getFailedLoginAttempts() { return failedLoginAttempts; }
    public LocalDateTime getLockedAt() { return lockedAt; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public LocalDateTime getEmailVerifiedAt() { return emailVerifiedAt; }
    public LocalDateTime getPasswordChangedAt() { return passwordChangedAt; }

    public void removePreference(String key) {
        if (this.preferences != null) {
            this.preferences.remove(key);
            markAsUpdated();
        }
    }
}
