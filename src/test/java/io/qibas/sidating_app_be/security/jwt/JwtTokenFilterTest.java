package io.qibas.sidating_app_be.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.io.IOException;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("JwtTokenFilter Tests")
class JwtTokenFilterTest {

    @InjectMocks
    private JwtTokenFilter jwtTokenFilter;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    private String validToken;
    private String testUsername;
    private UserDetails testUserDetails;

    @BeforeEach
    void setUp() {
        validToken = "valid.jwt.token";
        testUsername = "johndoe";
        testUserDetails = new User(testUsername, "password", Collections.emptyList());
    }

    @Nested
    @DisplayName("doFilterInternal")
    class DoFilterInternalTests {

        @Test
        @DisplayName("Should set authentication with valid JWT token")
        void testDoFilterInternal_ValidToken() throws ServletException, IOException {
            when(request.getHeader("Authorization")).thenReturn("Bearer " + validToken);
            when(jwtUtils.validateJwtToken(validToken)).thenReturn(true);
            when(jwtUtils.getUserNameFromJwtToken(validToken)).thenReturn(testUsername);
            when(userDetailsService.loadUserByUsername(testUsername)).thenReturn(testUserDetails);

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            verify(filterChain, times(1)).doFilter(request, response);
            verify(userDetailsService, times(1)).loadUserByUsername(testUsername);
            // Verify SecurityContext was set
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            assertNotNull(auth);
        }

        @Test
        @DisplayName("Should skip authentication when token is null")
        void testDoFilterInternal_NoToken() throws ServletException, IOException {
            when(request.getHeader("Authorization")).thenReturn(null);

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            verify(filterChain, times(1)).doFilter(request, response);
            verify(jwtUtils, never()).validateJwtToken(any());
            verify(userDetailsService, never()).loadUserByUsername(any());
        }

        @Test
        @DisplayName("Should skip authentication when token is invalid")
        void testDoFilterInternal_InvalidToken() throws ServletException, IOException {
            when(request.getHeader("Authorization")).thenReturn("Bearer invalid.token");
            when(jwtUtils.validateJwtToken("invalid.token")).thenReturn(false);

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            verify(filterChain, times(1)).doFilter(request, response);
            verify(userDetailsService, never()).loadUserByUsername(any());
        }

        @Test
        @DisplayName("Should handle exception gracefully")
        void testDoFilterInternal_Exception() throws ServletException, IOException {
            when(request.getHeader("Authorization")).thenReturn("Bearer " + validToken);
            when(jwtUtils.validateJwtToken(validToken)).thenThrow(new RuntimeException("Token error"));

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            verify(response, times(1)).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            // Should NOT continue filter chain on error
            verify(filterChain, never()).doFilter(request, response);
        }

        @Test
        @DisplayName("Should return 401 when user not found")
        void testDoFilterInternal_UserNotFound() throws ServletException, IOException {
            when(request.getHeader("Authorization")).thenReturn("Bearer " + validToken);
            when(jwtUtils.validateJwtToken(validToken)).thenReturn(true);
            when(jwtUtils.getUserNameFromJwtToken(validToken)).thenReturn(testUsername);
            when(userDetailsService.loadUserByUsername(testUsername))
                    .thenThrow(new org.springframework.security.core.userdetails.UsernameNotFoundException("User not found"));

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            verify(response, times(1)).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        }

        @Test
        @DisplayName("Should continue chain even after setting authentication")
        void testDoFilterInternal_ContinueChain() throws ServletException, IOException {
            when(request.getHeader("Authorization")).thenReturn("Bearer " + validToken);
            when(jwtUtils.validateJwtToken(validToken)).thenReturn(true);
            when(jwtUtils.getUserNameFromJwtToken(validToken)).thenReturn(testUsername);
            when(userDetailsService.loadUserByUsername(testUsername)).thenReturn(testUserDetails);

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            verify(filterChain, times(1)).doFilter(request, response);
        }

        @Test
        @DisplayName("Should reject token without Bearer prefix")
        void testDoFilterInternal_NoBearer() throws ServletException, IOException {
            when(request.getHeader("Authorization")).thenReturn(validToken);

            jwtTokenFilter.doFilterInternal(request, response, filterChain);

            verify(jwtUtils, never()).validateJwtToken(any());
            verify(filterChain, times(1)).doFilter(request, response);
        }
    }

    // @Nested
    // @DisplayName("parseJwt")
    // class ParseJwtTests {

    //     @Test
    //     @DisplayName("Should extract token from Bearer header")
    //     void testParseJwt_ValidBearerHeader() {
    //         when(request.getHeader("Authorization")).thenReturn("Bearer " + validToken);

    //         jwtTokenFilter.doFilterInternal(request, response, filterChain);

    //         verify(jwtUtils, times(1)).validateJwtToken(validToken);
    //     }

    //     @Test
    //     @DisplayName("Should return null when header is null")
    //     void testParseJwt_NullHeader() {
    //         when(request.getHeader("Authorization")).thenReturn(null);

    //         jwtTokenFilter.doFilterInternal(request, response, filterChain);

    //         verify(jwtUtils, never()).validateJwtToken(any());
    //     }

    //     @Test
    //     @DisplayName("Should return null when header is empty")
    //     void testParseJwt_EmptyHeader() {
    //         when(request.getHeader("Authorization")).thenReturn("");

    //         jwtTokenFilter.doFilterInternal(request, response, filterChain);

    //         verify(jwtUtils, never()).validateJwtToken(any());
    //     }

    //     @Test
    //     @DisplayName("Should return null when Bearer prefix missing")
    //     void testParseJwt_NoBearerPrefix() {
    //         when(request.getHeader("Authorization")).thenReturn("Basic " + validToken);

    //         jwtTokenFilter.doFilterInternal(request, response, filterChain);

    //         verify(jwtUtils, never()).validateJwtToken(any());
    //     }

    //     @Test
    //     @DisplayName("Should handle Bearer with extra spaces")
    //     void testParseJwt_ExtraSpaces() {
    //         when(request.getHeader("Authorization")).thenReturn("Bearer  " + validToken);
    //         when(jwtUtils.validateJwtToken(validToken)).thenReturn(true);
    //         when(jwtUtils.getUserNameFromJwtToken(validToken)).thenReturn(testUsername);
    //         when(userDetailsService.loadUserByUsername(testUsername)).thenReturn(testUserDetails);

    //         jwtTokenFilter.doFilterInternal(request, response, filterChain);

    //         verify(jwtUtils, times(1)).validateJwtToken(validToken);
    //     }
    // }
}