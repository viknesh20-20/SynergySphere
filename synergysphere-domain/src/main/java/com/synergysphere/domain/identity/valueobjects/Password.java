package com.synergysphere.domain.identity.valueobjects;

import java.util.Objects;

import com.synergysphere.domain.shared.ValueObject;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Password value object for Identity & Access bounded context
 */
@Embeddable
public class Password implements ValueObject {
    private static final int MIN_LENGTH = 8;
    private static final int MAX_LENGTH = 128;

    @Column(name = "password_hash", nullable = false)
    private final String hashedValue;

    // Default constructor for JPA
    protected Password() {
        this.hashedValue = null;
    }

    public Password(String plainTextPassword) {
        if (plainTextPassword == null || plainTextPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        
        if (plainTextPassword.length() < MIN_LENGTH) {
            throw new IllegalArgumentException("Password must be at least " + MIN_LENGTH + " characters long");
        }
        
        if (plainTextPassword.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Password must not exceed " + MAX_LENGTH + " characters");
        }
        
        // In a real implementation, this would use BCrypt or similar
        this.hashedValue = hashPassword(plainTextPassword);
    }

    // Constructor for already hashed passwords (e.g., from database)
    private Password(String hashedValue, boolean isAlreadyHashed) {
        if (isAlreadyHashed) {
            this.hashedValue = hashedValue;
        } else {
            throw new IllegalArgumentException("Use public constructor for plain text passwords");
        }
    }

    public static Password fromHash(String hashedValue) {
        if (hashedValue == null || hashedValue.trim().isEmpty()) {
            throw new IllegalArgumentException("Hashed password cannot be null or empty");
        }
        return new Password(hashedValue, true);
    }

    private String hashPassword(String plainText) {
        // Simplified hashing - in production, use BCrypt
        return "hashed_" + plainText.hashCode();
    }

    public boolean matches(String plainTextPassword) {
        return hashedValue.equals(hashPassword(plainTextPassword));
    }

    public String getHashedValue() {
        return hashedValue;
    }

    public String getValue() {
        return hashedValue;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Password password = (Password) o;
        return Objects.equals(hashedValue, password.hashedValue);
    }

    @Override
    public int hashCode() {
        return Objects.hash(hashedValue);
    }
}
