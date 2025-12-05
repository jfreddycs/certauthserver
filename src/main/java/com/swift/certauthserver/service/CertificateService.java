package com.swift.certauthserver.service;

import com.swift.certauthserver.dto.CertificateInfo;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.security.cert.X509Certificate;
import java.util.Date;

@Service
public class CertificateService {

    private static final Logger logger = LoggerFactory.getLogger(CertificateService.class);

    public CertificateInfo extractCertificateInfo(HttpServletRequest request) {
        CertificateInfo certInfo = new CertificateInfo();

        try {
            X509Certificate[] certificates = (X509Certificate[])
                    request.getAttribute("jakarta.servlet.request.X509Certificate");

            if (certificates == null || certificates.length == 0) {
                certInfo.setValid(false);
                return certInfo;
            }

            X509Certificate clientCert = certificates[0];

            // Extract certificate information
            certInfo.setSubject(clientCert.getSubjectX500Principal().getName());
            certInfo.setIssuer(clientCert.getIssuerX500Principal().getName());
            certInfo.setSerialNumber(clientCert.getSerialNumber().toString(16));
            certInfo.setNotBefore(clientCert.getNotBefore());
            certInfo.setNotAfter(clientCert.getNotAfter());
            certInfo.setSignatureAlgorithm(clientCert.getSigAlgName());
            certInfo.setVersion(clientCert.getVersion());
            certInfo.setCommonName(extractCommonName(clientCert.getSubjectX500Principal().getName()));

            // Validate certificate
            try {
                clientCert.checkValidity();
                certInfo.setValid(true);
                logger.debug("Certificate validated successfully for: {}", certInfo.getCommonName());
            } catch (Exception e) {
                certInfo.setValid(false);
                logger.warn("Certificate validation failed: {}", e.getMessage());
            }

        } catch (Exception e) {
            logger.error("Error extracting certificate info: {}", e.getMessage());
            certInfo.setValid(false);
        }

        return certInfo;
    }

    public String extractCommonName(HttpServletRequest request) {
        try {
            X509Certificate[] certificates = (X509Certificate[])
                    request.getAttribute("jakarta.servlet.request.X509Certificate");

            if (certificates == null || certificates.length == 0) {
                return null;
            }

            String subject = certificates[0].getSubjectX500Principal().getName();
            return extractCommonName(subject);
        } catch (Exception e) {
            logger.error("Error extracting CN: {}", e.getMessage());
            return null;
        }
    }

    private String extractCommonName(String subject) {
        if (subject == null) return null;

        String[] parts = subject.split(",");
        for (String part : parts) {
            String trimmed = part.trim();
            if (trimmed.startsWith("CN=")) {
                return trimmed.substring(3);
            }
        }
        return null;
    }

    public boolean validateCertificate(X509Certificate certificate) {
        try {
            certificate.checkValidity();
            return true;
        } catch (Exception e) {
            logger.warn("Certificate validation failed: {}", e.getMessage());
            return false;
        }
    }

    public Date getCertificateExpiration(HttpServletRequest request) {
        try {
            X509Certificate[] certificates = (X509Certificate[])
                    request.getAttribute("jakarta.servlet.request.X509Certificate");

            if (certificates == null || certificates.length == 0) {
                return null;
            }

            return certificates[0].getNotAfter();
        } catch (Exception e) {
            logger.error("Error getting certificate expiration: {}", e.getMessage());
            return null;
        }
    }
}