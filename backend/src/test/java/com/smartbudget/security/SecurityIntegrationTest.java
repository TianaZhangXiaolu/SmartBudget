
package com.smartbudget.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // 1. Request without JWT should return 401
    @Test
    void accessProtectedEndpointWithoutToken_shouldReturn401()
            throws Exception {

        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isUnauthorized());
    }

    // 2. Invalid JWT should return 401
    @Test
    void accessProtectedEndpointWithInvalidToken_shouldReturn401()
            throws Exception {

        mockMvc.perform(get("/api/projects")
                        .header(
                                "Authorization",
                                "Bearer invalid-token"
                        ))
                .andExpect(status().isUnauthorized());
    }

    // 3. Register, login and access protected endpoint with valid JWT
    @Test
    void accessProtectedEndpointWithValidToken_shouldReturn200()
            throws Exception {

        String token = registerAndLogin();

        mockMvc.perform(get("/api/projects")
                        .header(
                                "Authorization",
                                "Bearer " + token
                        ))
                .andExpect(status().isOk());
    }

    // 4. Register and login endpoints should be publicly accessible
    @Test
    void registerAndLoginWithoutToken_shouldSucceed()
            throws Exception {

        String suffix = UUID.randomUUID().toString().substring(0, 8);

        String username = "security_" + suffix;
        String email = "security_" + suffix + "@example.com";
        String password = "StrongPassword123!";

        // Register
        mockMvc.perform(post("/api/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                    "username": "%s",
                                    "email": "%s",
                                    "password": "%s"
                                }
                                """.formatted(username, email, password)))
                .andExpect(status().isCreated());

        // Login
        mockMvc.perform(post("/api/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "%s",
                                    "password": "%s"
                                }
                                """.formatted(email, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    // Helper: create a user and obtain a real JWT
    private String registerAndLogin() throws Exception {

        String suffix = UUID.randomUUID().toString().substring(0, 8);

        String username = "security_" + suffix;
        String email = "security_" + suffix + "@example.com";
        String password = "StrongPassword123!";

        mockMvc.perform(post("/api/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                    "username": "%s",
                                    "email": "%s",
                                    "password": "%s"
                                }
                                """.formatted(username, email, password)))
                .andExpect(status().isCreated());

        MvcResult loginResult = mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(APPLICATION_JSON)
                                .content("""
                                        {
                                            "email": "%s",
                                            "password": "%s"
                                        }
                                        """.formatted(email, password)))
                .andExpect(status().isOk())
                .andReturn();

        String responseBody =
                loginResult.getResponse().getContentAsString();

        return JsonPath.read(responseBody, "$.accessToken");
    }
    @Test
    void accessProtectedEndpointWithExpiredToken_shouldReturn401()
            throws Exception {

        String expiredToken = Jwts.builder()
                .subject("1")
                .issuedAt(new Date(System.currentTimeMillis() - 3600000))
                .expiration(new Date(System.currentTimeMillis() - 1800000))
                .signWith(Keys.hmacShaKeyFor(
                        System.getenv("JWT_SECRET").getBytes(StandardCharsets.UTF_8)
                ))
                .compact();

        mockMvc.perform(get("/api/projects")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userBShouldNotAccessUserAProject() throws Exception {

        // 1. Register and login User A
        String tokenA = registerAndLogin();

        // 2. User A creates a project
        MvcResult projectResult = mockMvc.perform(
                        post("/api/projects")
                                .header("Authorization", "Bearer " + tokenA)
                                .contentType(APPLICATION_JSON)
                                .content("""
                                    {
                                        "name": "Private Project",
                                        "description": "User A's private project",
                                        "currency": "EUR"
                                    }
                                    """))
                .andExpect(status().isCreated())
                .andReturn();

        Number projectIdValue = JsonPath.read(
                projectResult.getResponse().getContentAsString(),
                "$.id"
        );

        Long projectId = projectIdValue.longValue();

        // 3. Register and login User B
        String tokenB = registerAndLogin();

        // 4. User B tries to access User A's project
        mockMvc.perform(
                        get("/api/projects/" + projectId)
                                .header("Authorization", "Bearer " + tokenB)
                )
                .andExpect(status().isForbidden());
    }

}
