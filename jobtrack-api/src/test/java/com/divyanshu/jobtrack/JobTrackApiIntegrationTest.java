package com.divyanshu.jobtrack;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class JobTrackApiIntegrationTest {
    @Autowired MockMvc mvc;

    @Test
    void registrationAndLoginIssueTokensAndOwnedApplicationsCanBePagedAndProtected() throws Exception {
        String firstToken = token("first@example.com");
        String secondToken = token("second@example.com");
        String body = """
                {"company":"Acme","roleTitle":"SDE I","status":"APPLIED","jobUrl":"https://example.test/job","notes":"Backend","appliedAt":"2026-12-20"}
                """;
        String response = mvc.perform(post("/api/applications").header("Authorization", "Bearer " + firstToken)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andExpect(jsonPath("$.company").value("Acme"))
                .andReturn().getResponse().getContentAsString();
        String id = response.replaceAll("(?s).*\\\"id\\\":\\\"([^\\\"]+)\\\".*", "$1");

        mvc.perform(get("/api/applications").header("Authorization", "Bearer " + firstToken)
                        .param("status", "APPLIED").param("page", "0").param("size", "10"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].roleTitle").value("SDE I"));
        mvc.perform(get("/api/applications/" + id).header("Authorization", "Bearer " + secondToken))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/applications")).andExpect(status().isUnauthorized());
    }

    @Test
    void invalidApplicationRequestReturnsFieldErrors() throws Exception {
        String accessToken = token("validation@example.com");
        mvc.perform(post("/api/applications").header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"company\":\"\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").value("Validation failed"))
                .andExpect(jsonPath("$.fields").isArray());
    }

    private String token(String email) throws Exception {
        String json = "{\"email\":\"" + email + "\",\"password\":\"a-secure-password-123\"}";
        String response = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn().getResponse().getContentAsString();
        return response.replaceAll("(?s).*\\\"accessToken\\\":\\\"([^\\\"]+)\\\".*", "$1");
    }
}
