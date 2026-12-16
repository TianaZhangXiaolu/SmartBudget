package com.smartbudget.service;

import com.smartbudget.security.JwtService;
import com.smartbudget.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class JwtServiceTest {
    private JwtService jwtService;
    private static final String TEST_SECRET =
            "test-secret-key-for-jwt-testing-12345678901234567890";
    @BeforeEach
    void setup(){
        jwtService = new JwtService(TEST_SECRET);
    }

    @Test
    void shouldGenerateToken(){
        // Arrange
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        // Act
        String token = jwtService.generateToken(user);

        // Assert
        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void shouldExtractUserIdFromToken() {
        // Arrange
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        String token = jwtService.generateToken(user);

        // Act
        String userId = jwtService.extractUserId(token);

        // Assert
        assertEquals("1", userId);
    }
    @Test
    void shouldReturnTrueForValidToken() {
        // Arrange
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        String token = jwtService.generateToken(user);

        // Act
        boolean result = jwtService.isTokenValid(token, user);

        // Assert
        assertTrue(result);
    }
    @Test
    void shouldReturnFalseWhenTokenBelongsToAnotherUser() {
        // Arrange
        User user1 = mock(User.class);
        when(user1.getId()).thenReturn(1L);

        User user2 = mock(User.class);
        when(user2.getId()).thenReturn(2L);

        String token = jwtService.generateToken(user1);

        // Act
        boolean result = jwtService.isTokenValid(token, user2);

        // Assert
        assertFalse(result);
    }
    @Test
    void shouldReturnFalseForInvalidToken() {
        // Arrange
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        String invalidToken = "this.is.not.a.valid.jwt";

        // Act
        boolean result = jwtService.isTokenValid(invalidToken, user);

        // Assert
        assertFalse(result);
    }
    @Test
    void shouldReturnFalseWhenUserIsNull() {
        // Arrange
        String token = "some-token";

        // Act
        boolean result = jwtService.isTokenValid(token, null);

        // Assert
        assertFalse(result);
    }
    @Test
    void shouldReturnFalseWhenUserIdIsNull() {
        // Arrange
        User user = mock(User.class);
        when(user.getId()).thenReturn(null);

        String token = "some-token";

        // Act
        boolean result = jwtService.isTokenValid(token, user);

        // Assert
        assertFalse(result);
    }
}
