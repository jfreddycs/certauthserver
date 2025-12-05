package com.swift.certauthserver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CertauthserverApplication {

    private static final Logger logger = LoggerFactory.getLogger(CertauthserverApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(CertauthserverApplication.class, args);
        logger.info("🔐 Certificate Authentication Server started successfully!");
        logger.info("📍 Server URL: https://localhost:8443");
        logger.info("📍 Management: http://localhost:8444/management/health");
        logger.info("🔑 Client certificate authentication is required");
        logger.info("🧪 Available endpoints:");
        logger.info("   GET  https://localhost:8443/api/auth/me");
        logger.info("   GET  https://localhost:8443/api/auth/certificate");
        logger.info("   GET  https://localhost:8443/api/users");
        logger.info("   GET  https://localhost:8443/api/admin/dashboard");
        logger.info("");
        logger.info("📋 Test commands:");
        logger.info("   curl -k --cert-type PEM --cert certificates/user.pem --key certificates/user.pem https://localhost:8443/api/auth/me");
    }

}
