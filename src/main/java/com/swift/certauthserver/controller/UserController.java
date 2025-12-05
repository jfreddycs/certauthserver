package com.swift.certauthserver.controller;

import com.swift.certauthserver.dto.ApiResponse;
import com.swift.certauthserver.model.User;
import com.swift.certauthserver.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'READER')")
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers(
            @AuthenticationPrincipal String username) {

        logger.info("User list requested by: {}", username);

        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success(users, "/users"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponse<User>> getUserById(
            @PathVariable String id,
            @AuthenticationPrincipal String username) {

        logger.info("User {} requested by: {}", id, username);

        User user = userService.getUserById(id);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(ApiResponse.success(user, "/users/" + id));
    }

    @GetMapping("/profile")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'READER')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserProfile(
            @AuthenticationPrincipal String username) {

        logger.info("Profile requested by: {}", username);

        Map<String, Object> profile = userService.getUserProfile(username);
        return ResponseEntity.ok(ApiResponse.success(profile, "/users/profile"));
    }

    @GetMapping("/status")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'READER', 'SERVICE')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserStatus(
            @AuthenticationPrincipal String username) {

        return ResponseEntity.ok(ApiResponse.success(
                Map.of(
                        "username", username,
                        "authenticated", true,
                        "roles", getRolesForUser(username),
                        "serverTime", System.currentTimeMillis(),
                        "message", "Welcome to Certificate Authentication System"
                ),
                "/users/status"
        ));
    }

    private List<String> getRolesForUser(String username) {
        if (username.contains("admin")) {
            return List.of("ADMIN", "USER", "READER");
        } else if (username.contains("service")) {
            return List.of("SERVICE");
        } else {
            return List.of("USER", "READER");
        }
    }
}
