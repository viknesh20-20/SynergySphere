package com.synergysphere.interfaces.rest;

import com.synergysphere.application.user.UserApplicationService;
import com.synergysphere.application.user.dto.CreateUserCommand;
import com.synergysphere.application.user.dto.UpdateUserCommand;
import com.synergysphere.application.user.dto.UserDto;
import com.synergysphere.domain.identity.UserStatus;
import com.synergysphere.interfaces.rest.dto.ApiResponse;
import com.synergysphere.interfaces.rest.dto.ChangePasswordRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST Controller for User management
 * Provides comprehensive user CRUD operations and profile management
 */
@RestController
@RequestMapping("/api/v1/users")
@CrossOrigin(origins = "*", maxAge = 3600)
public class UserController {

    private final UserApplicationService userApplicationService;

    public UserController(UserApplicationService userApplicationService) {
        this.userApplicationService = userApplicationService;
    }

    /**
     * Create a new user
     * POST /api/v1/users
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserDto>> createUser(@Valid @RequestBody CreateUserCommand command) {
        try {
            UserDto user = userApplicationService.createUser(command);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(user, "User created successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to create user"));
        }
    }

    /**
     * Get user by ID
     * GET /api/v1/users/{id}
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<UserDto>> getUserById(@PathVariable UUID id) {
        return userApplicationService.getUserById(id)
            .map(user -> ResponseEntity.ok(ApiResponse.success(user)))
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get current user profile
     * GET /api/v1/users/me
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<UserDto>> getCurrentUser(@RequestAttribute("userId") UUID userId) {
        return userApplicationService.getUserById(userId)
            .map(user -> ResponseEntity.ok(ApiResponse.success(user)))
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Update user profile
     * PUT /api/v1/users/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER') and (#id == authentication.principal.id or hasRole('ADMIN'))")
    public ResponseEntity<ApiResponse<UserDto>> updateUser(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserCommand command) {
        try {
            UserDto user = userApplicationService.updateUser(id, command);
            return ResponseEntity.ok(ApiResponse.success(user, "User updated successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to update user"));
        }
    }

    /**
     * Update current user profile
     * PUT /api/v1/users/me
     */
    @PutMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<UserDto>> updateCurrentUser(
            @RequestAttribute("userId") UUID userId,
            @Valid @RequestBody UpdateUserCommand command) {
        try {
            UserDto user = userApplicationService.updateUser(userId, command);
            return ResponseEntity.ok(ApiResponse.success(user, "Profile updated successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to update profile"));
        }
    }

    /**
     * Update user status
     * PATCH /api/v1/users/{id}/status
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('USER') and (#id == authentication.principal.id or hasRole('ADMIN'))")
    public ResponseEntity<ApiResponse<UserDto>> updateUserStatus(
            @PathVariable UUID id,
            @RequestParam UserStatus status) {
        try {
            UserDto user = userApplicationService.updateUserStatus(id, status);
            return ResponseEntity.ok(ApiResponse.success(user, "Status updated successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to update status"));
        }
    }

    /**
     * Update current user status
     * PATCH /api/v1/users/me/status
     */
    @PatchMapping("/me/status")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<UserDto>> updateCurrentUserStatus(
            @RequestAttribute("userId") UUID userId,
            @RequestParam UserStatus status) {
        try {
            UserDto user = userApplicationService.updateUserStatus(userId, status);
            return ResponseEntity.ok(ApiResponse.success(user, "Status updated successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to update status"));
        }
    }

    /**
     * Change password
     * POST /api/v1/users/me/change-password
     */
    @PostMapping("/me/change-password")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @RequestAttribute("userId") UUID userId,
            @Valid @RequestBody ChangePasswordRequest request) {
        try {
            userApplicationService.changePassword(userId, request.getCurrentPassword(), request.getNewPassword());
            return ResponseEntity.ok(ApiResponse.success(null, "Password changed successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to change password"));
        }
    }

    /**
     * Activate user
     * POST /api/v1/users/{id}/activate
     */
    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserDto>> activateUser(@PathVariable UUID id) {
        try {
            UserDto user = userApplicationService.activateUser(id);
            return ResponseEntity.ok(ApiResponse.success(user, "User activated successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to activate user"));
        }
    }

    /**
     * Deactivate user
     * POST /api/v1/users/{id}/deactivate
     */
    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserDto>> deactivateUser(@PathVariable UUID id) {
        try {
            UserDto user = userApplicationService.deactivateUser(id);
            return ResponseEntity.ok(ApiResponse.success(user, "User deactivated successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to deactivate user"));
        }
    }

    /**
     * Unlock user account
     * POST /api/v1/users/{id}/unlock
     */
    @PostMapping("/{id}/unlock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserDto>> unlockUser(@PathVariable UUID id) {
        try {
            UserDto user = userApplicationService.unlockUser(id);
            return ResponseEntity.ok(ApiResponse.success(user, "User unlocked successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to unlock user"));
        }
    }

    /**
     * Search users
     * GET /api/v1/users/search?q={query}&limit={limit}
     */
    @GetMapping("/search")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<List<UserDto>>> searchUsers(
            @RequestParam String q,
            @RequestParam(defaultValue = "20") int limit) {
        try {
            List<UserDto> users = userApplicationService.searchUsers(q, limit);
            return ResponseEntity.ok(ApiResponse.success(users));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to search users"));
        }
    }

    /**
     * Get all active users
     * GET /api/v1/users/active
     */
    @GetMapping("/active")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<List<UserDto>>> getActiveUsers() {
        try {
            List<UserDto> users = userApplicationService.getActiveUsers();
            return ResponseEntity.ok(ApiResponse.success(users));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to get active users"));
        }
    }

    /**
     * Get users by status
     * GET /api/v1/users/by-status?status={status}
     */
    @GetMapping("/by-status")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<List<UserDto>>> getUsersByStatus(@RequestParam UserStatus status) {
        try {
            List<UserDto> users = userApplicationService.getUsersByStatus(status);
            return ResponseEntity.ok(ApiResponse.success(users));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to get users by status"));
        }
    }

    /**
     * Delete user (soft delete)
     * DELETE /api/v1/users/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable UUID id) {
        try {
            userApplicationService.deleteUser(id);
            return ResponseEntity.ok(ApiResponse.success(null, "User deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Failed to delete user"));
        }
    }
}
