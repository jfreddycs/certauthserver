package com.swift.certauthserver.controller;

import com.swift.certauthserver.dto.ApiResponse;
import com.swift.certauthserver.dto.CertificateInfo;
import com.swift.certauthserver.model.User;
import com.swift.certauthserver.service.CertificateService;
import com.swift.certauthserver.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private CertificateService certificateService;

    @Autowired
    private UserService userService;

    @GetMapping("/public/health")
    public ResponseEntity<ApiResponse<Map<String, String>>> health() {
        return ResponseEntity.ok(ApiResponse.success(
                Map.of(
                        "status", "healthy",
                        "service", "certificate-auth-server",
                        "timestamp", String.valueOf(System.currentTimeMillis()),
                        "authentication", "certificate-based"
                ),
                "/auth/public/health"
        ));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<User>> getCurrentUser(
            @AuthenticationPrincipal String username,
            HttpServletRequest request) {

        logger.info("User info requested by: {}", username);

        User user = userService.getCurrentUser(request);
        if (user == null) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("Authentication required", "/auth/me"));
        }

        return ResponseEntity.ok(ApiResponse.success(user, "/auth/me"));
    }

    @GetMapping("/certificate")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<CertificateInfo>> getCertificateInfo(
            HttpServletRequest request) {

        CertificateInfo certInfo = certificateService.extractCertificateInfo(request);

        if (!certInfo.isValid()) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("Invalid or missing certificate", "/auth/certificate"));
        }

        return ResponseEntity.ok(ApiResponse.success(certInfo, "/auth/certificate"));
    }

    @GetMapping("/validate")
    public ResponseEntity<ApiResponse<Map<String, Object>>> validateCertificate(
            HttpServletRequest request) {

        CertificateInfo certInfo = certificateService.extractCertificateInfo(request);
        String cn = certificateService.extractCommonName(request);

        Map<String, Object> validationResult = Map.of(
                "certificatePresent", cn != null,
                "commonName", cn,
                "valid", certInfo.isValid(),
                "subject", certInfo.getSubject(),
                "issuer", certInfo.getIssuer(),
                "notAfter", certInfo.getNotAfter(),
                "validationTime", new java.util.Date()
        );

        return ResponseEntity.ok(ApiResponse.success(validationResult, "/auth/validate"));
    }

    @GetMapping("/principal")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPrincipalInfo(
            Principal principal) {

        Map<String, Object> principalInfo = Map.of(
                "name", principal != null ? principal.getName() : "anonymous",
                "authenticated", principal != null,
                "principalClass", principal != null ? principal.getClass().getSimpleName() : null,
                "timestamp", System.currentTimeMillis()
        );

        return ResponseEntity.ok(ApiResponse.success(principalInfo, "/auth/principal"));
    }

    @GetMapping("/test")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<Map<String, String>>> testAuth(
            @AuthenticationPrincipal String username) {

        return ResponseEntity.ok(ApiResponse.success(
                Map.of(
                        "message", "Hello " + username + "!",
                        "status", "authenticated",
                        "access", "granted",
                        "timestamp", String.valueOf(System.currentTimeMillis())
                ),
                "/auth/test"
        ));
    }
}