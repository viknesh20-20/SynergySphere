package com.synergysphere.infrastructure.security;

import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Component;

/**
 * BCrypt implementation of PasswordEncoder
 * Uses Spring Security's BCrypt for secure password hashing
 */
@Component
public class BCryptPasswordEncoder implements PasswordEncoder {
    
    private final org.springframework.security.crypto.password.PasswordEncoder springEncoder;
    
    public BCryptPasswordEncoder() {
        this.springEncoder = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder(12);
    }
    
    @Override
    public String encode(String rawPassword) {
        if (rawPassword == null) {
            throw new IllegalArgumentException("Raw password cannot be null");
        }
        return springEncoder.encode(rawPassword);
    }
    
    @Override
    public boolean matches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        return springEncoder.matches(rawPassword, encodedPassword);
    }
    
    @Override
    public boolean upgradeEncoding(String encodedPassword) {
        if (encodedPassword == null) {
            return false;
        }
        return springEncoder.upgradeEncoding(encodedPassword);
    }
}
