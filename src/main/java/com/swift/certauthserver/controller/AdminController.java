package com.swift.certauthserver.controller;

import com.swift.certauthserver.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> adminDashboard(
            @AuthenticationPrincipal String username) {

        logger.info("Admin dashboard accessed by: {}", username);

        return ResponseEntity.ok(ApiResponse.success(
                Map.of(
                        "message", "Welcome to Admin Dashboard, " + username,
                        "features", new String[]{
                                "User Management",
                                "Certificate Management",
                                "System Configuration",
                                "Audit Logs"
                        },
                        "serverStats", Map.of(
                                "activeConnections", 5,
                                "certificateAuthEnabled", true,
                                "uptime", "1 hour"
                        ),
                        "timestamp", System.currentTimeMillis()
                ),
                "/admin/dashboard"
        ));
    }

    @GetMapping("/system/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> systemStats(
            @AuthenticationPrincipal String username) {

        logger.info("System stats requested by admin: {}", username);

        return ResponseEntity.ok(ApiResponse.success(
                Map.of(
                        "status", "operational",
                        "certificateAuth", Map.of(
                                "enabled", true,
                                "clientAuthRequired", true,
                                "trustedCAs", 1
                        ),
                        "memory", Map.of(
                                "used", "45%",
                                "free", "55%"
                        ),
                        "connections", Map.of(
                                "active", 3,
                                "max", 100
                        ),
                        "checkedBy", username,
                        "timestamp", System.currentTimeMillis()
                ),
                "/admin/system/stats"
        ));
    }

    @PostMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, String>>> createUser(
            @RequestBody Map<String, String> userData,
            @AuthenticationPrincipal String username) {

        logger.info("User creation requested by admin: {}", username);

        return ResponseEntity.ok(ApiResponse.success(
                Map.of(
                        "status", "success",
                        "message", "User created successfully",
                        "createdBy", username,
                        "userId", "user-" + System.currentTimeMillis(),
                        "username", userData.get("username"),
                        "email", userData.get("email")
                ),
                "/admin/users"
        ));
    }

    @GetMapping("/certificates")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> listCertificates(
            @AuthenticationPrincipal String username) {

        logger.info("Certificate list requested by admin: {}", username);

        return ResponseEntity.ok(ApiResponse.success(
                Map.of(
                        "certificates", new String[]{
                                "user@example.com (Valid until: 2024-12-31)",
                                "admin@example.com (Valid until: 2024-12-31)",
                                "service-account (Valid until: 2024-12-31)"
                        },
                        "total", 3,
                        "lastUpdated", new java.util.Date().toString(),
                        "requestedBy", username
                ),
                "/admin/certificates"
        ));
    }
}