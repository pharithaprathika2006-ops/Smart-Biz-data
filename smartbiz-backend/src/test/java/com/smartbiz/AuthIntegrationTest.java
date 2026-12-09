package com.smartbiz;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartbiz.dto.auth.LoginRequest;
import com.smartbiz.dto.auth.RegisterRequest;
import com.smartbiz.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void clean() {
        userRepository.deleteAll();
    }

    @Test
    void registerLoginAndProfileFlowShouldSucceed() throws Exception {
        RegisterRequest registerReq = new RegisterRequest("Test Employee", "emp.test@smartbiz.local", "Password123!");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerReq)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.accessToken").isNotEmpty())
            .andExpect(jsonPath("$.user.role").value("EMPLOYEE"));

        LoginRequest loginReq = new LoginRequest("emp.test@smartbiz.local", "Password123!");
        String body = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginReq)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").isNotEmpty())
            .andReturn()
            .getResponse()
            .getContentAsString();

        String token = objectMapper.readTree(body).get("accessToken").asText();

        mockMvc.perform(get("/api/auth/me")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("emp.test@smartbiz.local"));
    }

    @Test
    void registerAndLoginShouldAcceptGmailYahooOutlookAndCompanyEmails() throws Exception {
        String[] validEmails = {
            "alice.tester@gmail.com",
            "bob.tester@yahoo.com",
            "carol.tester@outlook.com",
            "dave.tester@company.com"
        };

        for (String email : validEmails) {
            RegisterRequest registerReq = new RegisterRequest("Test User", email, "Password123!");

            mockMvc.perform(post("/api/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(registerReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value(email));

            LoginRequest loginReq = new LoginRequest(email, "Password123!");
            String body = mockMvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(loginReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();

            String token = objectMapper.readTree(body).get("accessToken").asText();

            mockMvc.perform(get("/api/auth/me")
                    .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email));
        }
    }

    @Test
    void duplicateEmailRegistrationShouldReturnConflictWithExpectedMessage() throws Exception {
        RegisterRequest first = new RegisterRequest("First User", "duplicate.user@gmail.com", "Password123!");
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(first)))
            .andExpect(status().isCreated());

        RegisterRequest second = new RegisterRequest("Second User", "Duplicate.User@gmail.com", "Password123!");
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(second)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value("This email is already registered."));
    }

    @Test
    void invalidEmailFormatShouldReturnBadRequest() throws Exception {
        RegisterRequest invalid = new RegisterRequest("Bad Email User", "not-an-email", "Password123!");
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalid)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.validationErrors.email").isNotEmpty());
    }

    @Test
    void healthEndpointAndAiStudioCorsPreflightShouldSucceed() throws Exception {
        mockMvc.perform(get("/api/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"));

        String[] previewOrigins = {
            "https://ais-dev-exokwe2figm5gtiub5ec4y-795746983016.asia-east1.run.app",
            "https://ais-pre-exokwe2figm5gtiub5ec4y-795746983016.asia-east1.run.app"
        };

        for (String origin : previewOrigins) {
            mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                    .options("/api/auth/register")
                    .header("Origin", origin)
                    .header("Access-Control-Request-Method", "POST")
                    .header("Access-Control-Request-Headers", "Content-Type,Authorization"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                    .header().string("Access-Control-Allow-Origin", origin));
        }
    }

    @Test
    void protectedEndpointWithoutTokenShouldReturnUnauthorized() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary"))
            .andExpect(status().isUnauthorized());
    }
}
