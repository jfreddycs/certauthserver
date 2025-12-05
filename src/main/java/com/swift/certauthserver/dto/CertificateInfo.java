package com.swift.certauthserver.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Date;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class CertificateInfo {
    private String subject;
    private String issuer;
    private String serialNumber;
    private Date notBefore;
    private Date notAfter;
    private String signatureAlgorithm;
    private int version;
    private boolean valid;
    private String commonName;

    public CertificateInfo() {}

    // Getters and Setters
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getIssuer() { return issuer; }
    public void setIssuer(String issuer) { this.issuer = issuer; }

    public String getSerialNumber() { return serialNumber; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }

    public Date getNotBefore() { return notBefore; }
    public void setNotBefore(Date notBefore) { this.notBefore = notBefore; }

    public Date getNotAfter() { return notAfter; }
    public void setNotAfter(Date notAfter) { this.notAfter = notAfter; }

    public String getSignatureAlgorithm() { return signatureAlgorithm; }
    public void setSignatureAlgorithm(String signatureAlgorithm) { this.signatureAlgorithm = signatureAlgorithm; }

    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }

    public boolean isValid() { return valid; }
    public void setValid(boolean valid) { this.valid = valid; }

    public String getCommonName() { return commonName; }
    public void setCommonName(String commonName) { this.commonName = commonName; }
}
