package com.swift.certauthserver;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CertificateValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testPublicHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/auth/public/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("healthy"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testUserEndpointWithMockUser() throws Exception {
        mockMvc.perform(get("/api/auth/test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.access").value("granted"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testAdminEndpointWithMockUser() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testUserAccessToAdminEndpointShouldFail() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    void testCertificateValidationEndpoint() throws Exception {
        mockMvc.perform(get("/api/auth/validate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.certificatePresent").isBoolean());
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER", "READER"})
    void testUserProfileEndpoint() throws Exception {
        mockMvc.perform(get("/api/users/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.username").value("user@example.com"));
    }

    @Test
    @WithMockUser(username = "service-account", roles = "SERVICE")
    void testServiceEndpoint() throws Exception {
        mockMvc.perform(get("/api/service/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.authenticatedAs").value("service-account"));
    }
}