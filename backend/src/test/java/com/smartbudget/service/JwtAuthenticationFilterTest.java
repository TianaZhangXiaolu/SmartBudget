
package com.smartbudget.service;

import com.smartbudget.repository.UserRepository;
import com.smartbudget.security.JwtAuthenticationFilter;
import com.smartbudget.security.JwtService;
import com.smartbudget.user.User;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {

    private JwtService jwtService;
    private UserRepository userRepository;
    private JwtAuthenticationFilter jwtFilter;

    @BeforeEach
    void setUp() {
        jwtService = mock(JwtService.class);
        userRepository = mock(UserRepository.class);

        jwtFilter = new JwtAuthenticationFilter(
                jwtService,
                userRepository
        );

        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // 1. No Authorization Header
    @Test
    void shouldContinueFilterChainWhenAuthorizationHeaderIsMissing()
            throws Exception {

        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        // Act
        jwtFilter.doFilter(request, response, filterChain);

        // Assert
        assertNull(SecurityContextHolder.getContext().getAuthentication());

        verifyNoInteractions(jwtService);
        verifyNoInteractions(userRepository);
        verify(filterChain).doFilter(request, response);
    }

    // 2. Authorization Header without Bearer prefix
    @Test
    void shouldIgnoreAuthorizationHeaderWithoutBearerPrefix()
            throws Exception {

        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Basic some-token");

        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        // Act
        jwtFilter.doFilter(request, response, filterChain);

        // Assert
        assertNull(SecurityContextHolder.getContext().getAuthentication());

        verifyNoInteractions(jwtService);
        verifyNoInteractions(userRepository);
        verify(filterChain).doFilter(request, response);
    }

    // 3. Valid Token
    @Test
    void shouldSetAuthenticationWhenTokenIsValid()
            throws Exception {

        // Arrange
        String token = "valid-jwt-token";

        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        when(jwtService.extractUserId(token)).thenReturn("1");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(jwtService.isTokenValid(token, user)).thenReturn(true);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);

        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        // Act
        jwtFilter.doFilter(request, response, filterChain);

        // Assert
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        assertNotNull(authentication);
        assertTrue(authentication.isAuthenticated());
        assertSame(user, authentication.getPrincipal());

        verify(jwtService).extractUserId(token);
        verify(userRepository).findById(1L);
        verify(jwtService).isTokenValid(token, user);
        verify(filterChain).doFilter(request, response);
    }

    // 4. Invalid Token
    @Test
    void shouldNotSetAuthenticationWhenTokenIsInvalid()
            throws Exception {

        // Arrange
        String token = "invalid-jwt-token";

        when(jwtService.extractUserId(token))
                .thenThrow(new JwtException("Invalid token"));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);

        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        // Act
        jwtFilter.doFilter(request, response, filterChain);

        // Assert
        assertNull(SecurityContextHolder.getContext().getAuthentication());

        verify(jwtService).extractUserId(token);
        verifyNoInteractions(userRepository);
        verify(filterChain).doFilter(request, response);
    }

    // 5. User does not exist
    @Test
    void shouldNotSetAuthenticationWhenUserDoesNotExist()
            throws Exception {

        // Arrange
        String token = "valid-jwt-token";

        when(jwtService.extractUserId(token)).thenReturn("999");
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);

        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        // Act
        jwtFilter.doFilter(request, response, filterChain);

        // Assert
        assertNull(SecurityContextHolder.getContext().getAuthentication());

        verify(jwtService).extractUserId(token);
        verify(userRepository).findById(999L);
        verify(jwtService, never()).isTokenValid(anyString(), any());
        verify(filterChain).doFilter(request, response);
    }
}
