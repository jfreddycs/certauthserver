package com.swift.certauthserver.service;

import com.swift.certauthserver.dto.CertificateInfo;
import com.swift.certauthserver.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class UserService {

    @Autowired
    private CertificateService certificateService;

    public User getCurrentUser(jakarta.servlet.http.HttpServletRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        String username = authentication.getName();
        CertificateInfo certInfo = certificateService.extractCertificateInfo(request);

        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setUsername(username);
        user.setEmail(username.contains("@") ? username : username + "@example.com");
        user.setCertificate(certInfo);

        // Map roles based on username
        List<String> roles = new ArrayList<>();
        if (username.contains("admin")) {
            roles.addAll(Arrays.asList("ADMIN", "USER", "READER"));
        } else if (username.contains("service")) {
            roles.add("SERVICE");
        } else {
            roles.addAll(Arrays.asList("USER", "READER"));
        }
        user.setRoles(roles);

        return user;
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();

        // Mock users for demonstration
        users.add(new User("1", "alice", "user@example.com", Arrays.asList("USER", "READER")));
        users.add(new User("2", "bob", "admin@example.com", Arrays.asList("ADMIN", "USER", "READER")));
        users.add(new User("3", "service", "service-account", Arrays.asList("SERVICE")));

        return users;
    }

    public User getUserById(String id) {
        return getAllUsers().stream()
                .filter(user -> user.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public Map<String, Object> getUserProfile(String username) {
        Map<String, Object> profile = new HashMap<>();
        profile.put("username", username);
        profile.put("authenticated", true);
        profile.put("roles", getRolesForUser(username));
        profile.put("timestamp", new Date());

        return profile;
    }

    private List<String> getRolesForUser(String username) {
        if (username.contains("admin")) {
            return Arrays.asList("ADMIN", "USER", "READER");
        } else if (username.contains("service")) {
            return Arrays.asList("SERVICE");
        } else {
            return Arrays.asList("USER", "READER");
        }
    }
}