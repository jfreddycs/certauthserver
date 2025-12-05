package com.swift.certauthserver.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.swift.certauthserver.dto.CertificateInfo;

import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class User {
    private String id;
    private String username;
    private String email;
    private List<String> roles;
    private LocalDateTime created;
    private boolean active;
    private CertificateInfo certificate;

    public User() {
        this.created = LocalDateTime.now();
        this.active = true;
    }

    public User(String id, String username, String email, List<String> roles) {
        this();
        this.id = id;
        this.username = username;
        this.email = email;
        this.roles = roles;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public List<String> getRoles() { return roles; }
    public void setRoles(List<String> roles) { this.roles = roles; }

    public LocalDateTime getCreated() { return created; }
    public void setCreated(LocalDateTime created) { this.created = created; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public CertificateInfo getCertificate() { return certificate; }
    public void setCertificate(CertificateInfo certificate) { this.certificate = certificate; }
}