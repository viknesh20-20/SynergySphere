package com.synergysphere;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Main application class for SynergySphere
 * Production-ready team collaboration platform MVP
 */
@SpringBootApplication(scanBasePackages = "com.synergysphere")
@EnableJpaRepositories(basePackages = "com.synergysphere.infrastructure.persistence")

@EnableAsync
@EnableTransactionManagement
public class SynergySphereApplication {

    public static void main(String[] args) {
        SpringApplication.run(SynergySphereApplication.class, args);
    }
}
