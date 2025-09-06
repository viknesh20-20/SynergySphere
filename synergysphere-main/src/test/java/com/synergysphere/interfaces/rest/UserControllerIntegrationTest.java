package com.synergysphere.interfaces.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.synergysphere.application.user.dto.CreateUserCommand;
import com.synergysphere.application.user.dto.UpdateUserCommand;
import com.synergysphere.domain.identity.User;
import com.synergysphere.domain.identity.UserRepository;
import com.synergysphere.domain.identity.UserStatus;
import com.synergysphere.infrastructure.security.PasswordEncoder;
import com.synergysphere.interfaces.rest.dto.ChangePasswordRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for UserController
 * Tests the complete flow from REST API to database
 */
@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("User Controller Integration Tests")
class UserControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;
    private User testUser;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        // Create a test user
        testUser = new User("testuser", "test@example.com", 
                           passwordEncoder.encode("password123"), "John", "Doe");
        testUser = userRepository.save(testUser);
    }

    @Test
    @DisplayName("Should create user successfully")
    @WithMockUser(roles = "ADMIN")
    void shouldCreateUserSuccessfully() throws Exception {
        CreateUserCommand command = new CreateUserCommand();
        command.setUsername("newuser");
        command.setEmail("newuser@example.com");
        command.setPassword("password123");
        command.setFirstName("Jane");
        command.setLastName("Smith");
        command.setJobTitle("Developer");
        command.setDepartment("Engineering");

        mockMvc.perform(post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User created successfully"))
                .andExpect(jsonPath("$.data.username").value("newuser"))
                .andExpect(jsonPath("$.data.email").value("newuser@example.com"))
                .andExpect(jsonPath("$.data.firstName").value("Jane"))
                .andExpect(jsonPath("$.data.lastName").value("Smith"))
                .andExpect(jsonPath("$.data.jobTitle").value("Developer"))
                .andExpect(jsonPath("$.data.department").value("Engineering"))
                .andExpect(jsonPath("$.data.isActive").value(true));
    }

    @Test
    @DisplayName("Should return validation error for invalid user creation")
    @WithMockUser(roles = "ADMIN")
    void shouldReturnValidationErrorForInvalidUserCreation() throws Exception {
        CreateUserCommand command = new CreateUserCommand();
        command.setUsername(""); // Invalid: empty username
        command.setEmail("invalid-email"); // Invalid: malformed email
        command.setPassword("123"); // Invalid: too short password
        command.setFirstName("Jane");
        command.setLastName("Smith");

        mockMvc.perform(post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return error when creating user with existing email")
    @WithMockUser(roles = "ADMIN")
    void shouldReturnErrorWhenCreatingUserWithExistingEmail() throws Exception {
        CreateUserCommand command = new CreateUserCommand();
        command.setUsername("anotheruser");
        command.setEmail("test@example.com"); // Same as testUser
        command.setPassword("password123");
        command.setFirstName("Jane");
        command.setLastName("Smith");

        mockMvc.perform(post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value("User with email already exists: test@example.com"));
    }

    @Test
    @DisplayName("Should get user by ID successfully")
    @WithMockUser(roles = "USER")
    void shouldGetUserByIdSuccessfully() throws Exception {
        mockMvc.perform(get("/api/v1/users/{id}", testUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(testUser.getId().toString()))
                .andExpect(jsonPath("$.data.username").value("testuser"))
                .andExpect(jsonPath("$.data.email").value("test@example.com"))
                .andExpect(jsonPath("$.data.firstName").value("John"))
                .andExpect(jsonPath("$.data.lastName").value("Doe"));
    }

    @Test
    @DisplayName("Should return 404 for non-existent user")
    @WithMockUser(roles = "USER")
    void shouldReturn404ForNonExistentUser() throws Exception {
        UUID nonExistentId = UUID.randomUUID();
        
        mockMvc.perform(get("/api/v1/users/{id}", nonExistentId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Should update user successfully")
    @WithMockUser(roles = "ADMIN")
    void shouldUpdateUserSuccessfully() throws Exception {
        UpdateUserCommand command = new UpdateUserCommand();
        command.setFirstName("Jane");
        command.setLastName("Smith");
        command.setJobTitle("Senior Developer");
        command.setDepartment("Engineering");
        command.setBio("Experienced software developer");
        
        Map<String, Object> preferences = new HashMap<>();
        preferences.put("theme", "dark");
        preferences.put("notifications", true);
        command.setPreferences(preferences);

        mockMvc.perform(put("/api/v1/users/{id}", testUser.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User updated successfully"))
                .andExpected(jsonPath("$.data.firstName").value("Jane"))
                .andExpect(jsonPath("$.data.lastName").value("Smith"))
                .andExpect(jsonPath("$.data.jobTitle").value("Senior Developer"))
                .andExpect(jsonPath("$.data.department").value("Engineering"))
                .andExpect(jsonPath("$.data.bio").value("Experienced software developer"));
    }

    @Test
    @DisplayName("Should update user status successfully")
    @WithMockUser(roles = "USER")
    void shouldUpdateUserStatusSuccessfully() throws Exception {
        mockMvc.perform(patch("/api/v1/users/{id}/status", testUser.getId())
                .param("status", "ONLINE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Status updated successfully"))
                .andExpect(jsonPath("$.data.status").value("ONLINE"));
    }

    @Test
    @DisplayName("Should change password successfully")
    @WithMockUser(roles = "USER")
    void shouldChangePasswordSuccessfully() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("password123");
        request.setNewPassword("newpassword123");
        request.setConfirmPassword("newpassword123");

        mockMvc.perform(post("/api/v1/users/me/change-password")
                .requestAttr("userId", testUser.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Password changed successfully"));
    }

    @Test
    @DisplayName("Should return error for incorrect current password")
    @WithMockUser(roles = "USER")
    void shouldReturnErrorForIncorrectCurrentPassword() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("wrongpassword");
        request.setNewPassword("newpassword123");
        request.setConfirmPassword("newpassword123");

        mockMvc.perform(post("/api/v1/users/me/change-password")
                .requestAttr("userId", testUser.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value("Current password is incorrect"));
    }

    @Test
    @DisplayName("Should activate user successfully")
    @WithMockUser(roles = "ADMIN")
    void shouldActivateUserSuccessfully() throws Exception {
        // First deactivate the user
        testUser.deactivate();
        userRepository.save(testUser);

        mockMvc.perform(post("/api/v1/users/{id}/activate", testUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User activated successfully"))
                .andExpect(jsonPath("$.data.isActive").value(true));
    }

    @Test
    @DisplayName("Should deactivate user successfully")
    @WithMockUser(roles = "ADMIN")
    void shouldDeactivateUserSuccessfully() throws Exception {
        mockMvc.perform(post("/api/v1/users/{id}/deactivate", testUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User deactivated successfully"))
                .andExpect(jsonPath("$.data.isActive").value(false));
    }

    @Test
    @DisplayName("Should unlock user successfully")
    @WithMockUser(roles = "ADMIN")
    void shouldUnlockUserSuccessfully() throws Exception {
        // First lock the user
        for (int i = 0; i < 5; i++) {
            testUser.recordFailedLogin();
        }
        userRepository.save(testUser);

        mockMvc.perform(post("/api/v1/users/{id}/unlock", testUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User unlocked successfully"))
                .andExpect(jsonPath("$.data.isLocked").value(false))
                .andExpect(jsonPath("$.data.failedLoginAttempts").value(0));
    }

    @Test
    @DisplayName("Should search users successfully")
    @WithMockUser(roles = "USER")
    void shouldSearchUsersSuccessfully() throws Exception {
        mockMvc.perform(get("/api/v1/users/search")
                .param("q", "John")
                .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].firstName").value("John"));
    }

    @Test
    @DisplayName("Should get active users successfully")
    @WithMockUser(roles = "USER")
    void shouldGetActiveUsersSuccessfully() throws Exception {
        mockMvc.perform(get("/api/v1/users/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("Should get users by status successfully")
    @WithMockUser(roles = "USER")
    void shouldGetUsersByStatusSuccessfully() throws Exception {
        mockMvc.perform(get("/api/v1/users/by-status")
                .param("status", "OFFLINE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("Should delete user successfully")
    @WithMockUser(roles = "ADMIN")
    void shouldDeleteUserSuccessfully() throws Exception {
        mockMvc.perform(delete("/api/v1/users/{id}", testUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User deleted successfully"));
    }

    @Test
    @DisplayName("Should require authentication for protected endpoints")
    void shouldRequireAuthenticationForProtectedEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/users/{id}", testUser.getId()))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should require admin role for admin endpoints")
    @WithMockUser(roles = "USER")
    void shouldRequireAdminRoleForAdminEndpoints() throws Exception {
        CreateUserCommand command = new CreateUserCommand();
        command.setUsername("newuser");
        command.setEmail("newuser@example.com");
        command.setPassword("password123");
        command.setFirstName("Jane");
        command.setLastName("Smith");

        mockMvc.perform(post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/users/{id}/activate", testUser.getId()))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/v1/users/{id}", testUser.getId()))
                .andExpect(status().isForbidden());
    }
}
