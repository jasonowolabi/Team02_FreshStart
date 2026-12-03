package com.freshstart.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.freshstart.dto.request.LoginRequest;
import com.freshstart.dto.response.AuthResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class FreshStartIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void publicEndpoints_returnSeededContent() throws Exception {
        mockMvc.perform(get("/api/v1/onboarding-guides"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").exists());

        mockMvc.perform(get("/api/v1/faqs").param("query", "hostel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].question").exists());
    }

    @Test
    void studentLoginAndChecklistAccess_succeeds() throws Exception {
        LoginRequest login = new LoginRequest("amina.okafor@student.edu.ng", "Student123!");
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn();

        AuthResponse auth = objectMapper.readValue(result.getResponse().getContentAsString(), AuthResponse.class);

        mockMvc.perform(get("/api/v1/checklists")
                        .header("Authorization", "Bearer " + auth.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].progressPercentage").value(20.0));
    }

    @Test
    void studentAccessingAdminEndpoint_isForbidden() throws Exception {
        LoginRequest login = new LoginRequest("amina.okafor@student.edu.ng", "Student123!");
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn();

        AuthResponse auth = objectMapper.readValue(result.getResponse().getContentAsString(), AuthResponse.class);

        mockMvc.perform(delete("/api/v1/admin/faqs/1")
                        .header("Authorization", "Bearer " + auth.token()))
                .andExpect(status().isForbidden());
    }
}
