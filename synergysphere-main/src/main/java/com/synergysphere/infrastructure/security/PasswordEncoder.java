package com.synergysphere.infrastructure.security;

/**
 * Password encoder interface for domain layer
 * Abstracts password encoding/hashing implementation
 */
public interface PasswordEncoder {
    
    /**
     * Encode a raw password
     */
    String encode(String rawPassword);
    
    /**
     * Check if raw password matches encoded password
     */
    boolean matches(String rawPassword, String encodedPassword);
    
    /**
     * Check if password needs to be re-encoded (for algorithm upgrades)
     */
    boolean upgradeEncoding(String encodedPassword);
}
