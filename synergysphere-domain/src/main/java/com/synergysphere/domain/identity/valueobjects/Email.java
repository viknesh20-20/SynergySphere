package com.synergysphere.domain.identity.valueobjects;

import java.util.Objects;
import java.util.regex.Pattern;

import com.synergysphere.domain.shared.ValueObject;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Email value object for Identity & Access bounded context
 */
@Embeddable
public class Email implements ValueObject {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );

    @Column(name = "email", unique = true, nullable = false)
    private final String value;

    // Default constructor for JPA
    protected Email() {
        this.value = null;
    }

    public Email(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        
        String trimmedValue = value.trim().toLowerCase();
        if (!EMAIL_PATTERN.matcher(trimmedValue).matches()) {
            throw new IllegalArgumentException("Invalid email format: " + value);
        }
        
        this.value = trimmedValue;
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Email email = (Email) o;
        return Objects.equals(value, email.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
