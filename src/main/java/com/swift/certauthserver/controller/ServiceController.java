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
@RequestMapping("/service")
public class ServiceController {

    private static final Logger logger = LoggerFactory.getLogger(ServiceController.class);

    @GetMapping("/health")
    @PreAuthorize("hasRole('SERVICE')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> serviceHealth(
            @AuthenticationPrincipal String username) {

        logger.info("Service health check by: {}", username);

        return ResponseEntity.ok(ApiResponse.success(
                Map.of(
                        "service", "certificate-auth-service",
                        "status", "healthy",
                        "authenticatedAs", username,
                        "serviceType", "microservice",
                        "timestamp", System.currentTimeMillis()
                ),
                "/service/health"
        ));
    }

    @PostMapping("/process")
    @PreAuthorize("hasRole('SERVICE')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> processRequest(
            @RequestBody Map<String, Object> request,
            @AuthenticationPrincipal String username) {

        logger.info("Service request processed by: {}", username);

        return ResponseEntity.ok(ApiResponse.success(
                Map.of(
                        "processed", true,
                        "requestId", request.get("id"),
                        "processedBy", username,
                        "result", "SUCCESS",
                        "processingTime", "50ms",
                        "timestamp", System.currentTimeMillis()
                ),
                "/service/process"
        ));
    }

    @GetMapping("/info")
    @PreAuthorize("hasRole('SERVICE')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> serviceInfo(
            @AuthenticationPrincipal String username) {

        return ResponseEntity.ok(ApiResponse.success(
                Map.of(
                        "serviceName", "Certificate Authentication Service",
                        "version", "1.0.0",
                        "authentication", "mTLS",
                        "authenticatedService", username,
                        "capabilities", new String[]{
                                "Certificate validation",
                                "User authentication",
                                "Role-based authorization"
                        }
                ),
                "/service/info"
        ));
    }
}