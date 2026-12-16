package com.smartbudget.controller;

import com.smartbudget.dto.user.LoginResponse;
import com.smartbudget.exception.DuplicateUserException;
import com.smartbudget.exception.InvalidCredentialsException;
import com.smartbudget.user.UserService;
import com.smartbudget.dto.user.UserResponse;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.http.MediaType;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;
    @Test
    void shouldRegisterUserSuccessfully() throws Exception{
        UserResponse response = new UserResponse(
          1L,
          "Tiana",
          "tiana@example.com"
        );
        when(userService.registerUser(
                "Tiana",
                "tiana@example.com",
                "12345678"
        )).thenReturn(response);
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                    "username": "Tiana",
                                    "email": "tiana@example.com",
                                    "password": "12345678"
                                }
                                """

                ))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("Tiana"))
                .andExpect(jsonPath("$.email").value("tiana@example.com"));
        verify(userService, times(1)).registerUser(
                "Tiana",
                "tiana@example.com",
                "12345678"
        );


    }
    // 2. Duplicate email
    @Test
    void shouldRejectDuplicateEmail() throws Exception {

        when(userService.registerUser(
                "Tiana",
                "tiana@example.com",
                "12345678"
        )).thenThrow(new DuplicateUserException("Email already exists"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "username": "Tiana",
                                    "email": "tiana@example.com",
                                    "password": "12345678"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Email already exists"));
    }


    // 3. Duplicate username
    @Test
    void shouldRejectDuplicateUsername() throws Exception {

        when(userService.registerUser(
                "Tiana",
                "other@example.com",
                "12345678"
        )).thenThrow(new DuplicateUserException("Username already exists"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "username": "Tiana",
                                    "email": "other@example.com",
                                    "password": "12345678"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Username already exists"));
    }


    // 4. Invalid request body
    @Test
    void shouldRejectInvalidRegistrationRequest() throws Exception {

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "username": "",
                                    "email": "invalid-email",
                                    "password": "12345678"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists());


        verifyNoInteractions(userService);
    }
    //Login Successful
    @Test
    void shouldLoginSuccessfully() throws Exception {
        LoginResponse response = new LoginResponse(
                "test-jwt-token",
                "Bearer",
                1L,
                "Tiana",
                "test@example.com"
        );
        when(userService.login("test@example.com", "password123"))
                .thenReturn(response);
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "test@example.com",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("test-jwt-token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.username").value("Tiana"))
                .andExpect(jsonPath("$.email").value("test@example.com"));

        verify(userService).login("test@example.com", "password123");
    }

    @Test
    void shouldRejectInvalidLogin() throws Exception {

        when(userService.login("test@example.com", "wrongpassword"))
                .thenThrow(new InvalidCredentialsException(
                        "Invalid email or password"
                ));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "test@example.com",
                                "password": "wrongpassword"
                            }
                            """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message")
                        .value("Invalid email or password"));

        verify(userService).login("test@example.com", "wrongpassword");
    }

    @Test
    void shouldRejectInvalidLoginRequest() throws Exception {

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "invalid-email",
                                "password": ""
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }



}
