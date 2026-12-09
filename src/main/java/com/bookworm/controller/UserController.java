package com.bookworm.controller;

import com.bookworm.dto.UserDto;
import com.bookworm.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "Authentication & Users", description = "User profile and user management operations")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Get current logged-in user profile")
    public ResponseEntity<UserDto.Response> getCurrentUser(
            @Parameter(hidden = true)
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long currentUserId
    ) {
        UserDto.Response response = userService.getCurrentUser(currentUserId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/me")
    @Operation(summary = "Update current user profile")
    public ResponseEntity<UserDto.Response> updateCurrentUser(
            @Parameter(hidden = true)
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long currentUserId,
            @Valid @RequestBody UserDto.UpdateRequest request
    ) {
        UserDto.Response response = userService.updateCurrentUser(currentUserId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "List all users (Admin only)")
    public ResponseEntity<UserDto.ListResponse> getAllUsers(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "limit", defaultValue = "10") int limit
    ) {
        UserDto.ListResponse response = userService.getAllUsers(page, limit);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID (Admin or Self)")
    public ResponseEntity<UserDto.Response> getUserById(@PathVariable("id") Long id) {
        UserDto.Response response = userService.getUserById(id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user by ID (Admin only)")
    public ResponseEntity<Void> deleteUserById(@PathVariable("id") Long id) {
        userService.deleteUserById(id);
        return ResponseEntity.noContent().build();
    }
}
