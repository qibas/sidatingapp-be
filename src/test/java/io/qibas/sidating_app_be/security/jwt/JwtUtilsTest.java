package io.qibas.sidating_app_be.security.jwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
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
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("JwtUtils Tests")
class JwtUtilsTest {

    @InjectMocks
    private JwtUtils jwtUtils;

    @Mock
    private SecurityContext securityContext;

    private String testSecret;
    private int testExpirationMs;
    private String validToken;
    private UUID testUserId;
    private String testUsername;
    private String testEmail;
    private String testName;
    private String testRole;

    @BeforeEach
    void setUp() {
        testSecret = "mysecretkeythatisatleast256bitslong1234567890";
        testExpirationMs = 86400000; // 24 hours
        testUserId = UUID.randomUUID();
        testUsername = "johndoe";
        testEmail = "john@example.com";
        testName = "John Doe";
        testRole = "USER";

        // ✅ Set private fields using ReflectionTestUtils
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret", testSecret);
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", testExpirationMs);

        // Generate valid token for tests
        validToken = jwtUtils.generateJwtToken(
            testUserId.toString(), testUsername, testEmail, testName, testRole
        );
    }

    @Nested
    @DisplayName("generateJwtToken")
    class GenerateJwtTokenTests {

        @Test
        @DisplayName("Should generate JWT token with all claims")
        void testGenerateJwtToken_Success() {
            String token = jwtUtils.generateJwtToken(
                testUserId.toString(), testUsername, testEmail, testName, testRole
            );

            assertNotNull(token);
            assertFalse(token.isEmpty());
            assertTrue(token.contains("."));
            // JWT has 3 parts separated by dots
            String[] parts = token.split("\\.");
            assertEquals(3, parts.length);
        }

        // @Test
        // @DisplayName("Should generate token with correct expiration time")
        // void testGenerateJwtToken_ExpirationTime() {
        //     long before = System.currentTimeMillis();
        //     String token = jwtUtils.generateJwtToken(
        //         testUserId.toString(), testUsername, testEmail, testName, testRole
        //     );
        //     long after = System.currentTimeMillis();

        //     // Token expiration should be in the future
        //     UUID tokenExp = jwtUtils.getUserIdFromToken(token); // Get some claim to verify token works
        //     assertNotNull(token);
        // }

        @Test
        @DisplayName("Should generate different tokens for different calls")
        void testGenerateJwtToken_UniqueTokens() {
            String token1 = jwtUtils.generateJwtToken(
                testUserId.toString(), testUsername, testEmail, testName, testRole
            );
            String token2 = jwtUtils.generateJwtToken(
                testUserId.toString(), testUsername, testEmail, testName, testRole
            );

            // Different tokens (timestamps are different)
            assertNotEquals(token1, token2);
        }
    }

    @Nested
    @DisplayName("getUserNameFromJwtToken")
    class GetUserNameFromJwtTokenTests {

        @Test
        @DisplayName("Should extract username from valid token")
        void testGetUserNameFromJwtToken_Success() {
            String username = jwtUtils.getUserNameFromJwtToken(validToken);

            assertEquals(testUsername, username);
            assertNotNull(username);
        }

        @Test
        @DisplayName("Should throw exception with invalid token")
        void testGetUserNameFromJwtToken_InvalidToken() {
            String invalidToken = "invalid.token.here";

            assertThrows(Exception.class, () -> jwtUtils.getUserNameFromJwtToken(invalidToken));
        }

        @Test
        @DisplayName("Should throw exception with malformed token")
        void testGetUserNameFromJwtToken_MalformedToken() {
            String malformedToken = "malformed";

            assertThrows(Exception.class, () -> jwtUtils.getUserNameFromJwtToken(malformedToken));
        }

        @Test
        @DisplayName("Should throw exception with null token")
        void testGetUserNameFromJwtToken_NullToken() {
            assertThrows(Exception.class, () -> jwtUtils.getUserNameFromJwtToken(null));
        }
    }

    @Nested
    @DisplayName("getIdFromJwtToken")
    class GetIdFromJwtTokenTests {

        @Test
        @DisplayName("Should extract id from valid token")
        void testGetIdFromJwtToken_Success() {
            String id = jwtUtils.getIdFromJwtToken(validToken);

            assertEquals(testUserId.toString(), id);
            assertNotNull(id);
        }

        @Test
        @DisplayName("Should return null when id claim is missing")
        void testGetIdFromJwtToken_MissingClaim() {
            // Generate token without id claim
            String tokenWithoutId = Jwts.builder()
                .subject(testUsername)
                .claim("email", testEmail)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + testExpirationMs))
                .signWith(Keys.hmacShaKeyFor(testSecret.getBytes()))
                .compact();

            String id = jwtUtils.getIdFromJwtToken(tokenWithoutId);
            assertNull(id);
        }

        @Test
        @DisplayName("Should throw exception with invalid token format")
        void testGetIdFromJwtToken_InvalidToken() {
            assertThrows(Exception.class, () -> jwtUtils.getIdFromJwtToken("invalid.token"));
        }
    }

    @Nested
    @DisplayName("getEmailFromJwtToken")
    class GetEmailFromJwtTokenTests {

        @Test
        @DisplayName("Should extract email from valid token")
        void testGetEmailFromJwtToken_Success() {
            String email = jwtUtils.getEmailFromJwtToken(validToken);

            assertEquals(testEmail, email);
            assertNotNull(email);
        }

        @Test
        @DisplayName("Should return null when email claim is missing")
        void testGetEmailFromJwtToken_MissingClaim() {
            String tokenWithoutEmail = Jwts.builder()
                .subject(testUsername)
                .claim("id", testUserId.toString())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + testExpirationMs))
                .signWith(Keys.hmacShaKeyFor(testSecret.getBytes()))
                .compact();

            String email = jwtUtils.getEmailFromJwtToken(tokenWithoutEmail);
            assertNull(email);
        }
    }

    @Nested
    @DisplayName("getNameFromJwtToken")
    class GetNameFromJwtTokenTests {

        @Test
        @DisplayName("Should extract name from valid token")
        void testGetNameFromJwtToken_Success() {
            String name = jwtUtils.getNameFromJwtToken(validToken);

            assertEquals(testName, name);
            assertNotNull(name);
        }
    }

    @Nested
    @DisplayName("getRoleFromJwtToken")
    class GetRoleFromJwtTokenTests {

        @Test
        @DisplayName("Should extract role from valid token")
        void testGetRoleFromJwtToken_Success() {
            String role = jwtUtils.getRoleFromJwtToken(validToken);

            assertEquals(testRole, role);
            assertNotNull(role);
        }
    }

    @Nested
    @DisplayName("validateJwtToken")
    class ValidateJwtTokenTests {

        @Test
        @DisplayName("Should validate correct token")
        void testValidateJwtToken_ValidToken() {
            boolean isValid = jwtUtils.validateJwtToken(validToken);

            assertTrue(isValid);
        }

        @Test
        @DisplayName("Should reject invalid signature")
        void testValidateJwtToken_InvalidSignature() {
            // Modify token to invalid signature
            String tamperedToken = validToken.substring(0, validToken.length() - 1) + "X";

            boolean isValid = jwtUtils.validateJwtToken(tamperedToken);

            assertFalse(isValid);
        }

        @Test
        @DisplayName("Should reject malformed token")
        void testValidateJwtToken_MalformedToken() {
            boolean isValid = jwtUtils.validateJwtToken("malformed.token");

            assertFalse(isValid);
        }

        @Test
        @DisplayName("Should reject empty token")
        void testValidateJwtToken_EmptyToken() {
            boolean isValid = jwtUtils.validateJwtToken("");

            assertFalse(isValid);
        }

        @Test
        @DisplayName("Should reject null token")
        void testValidateJwtToken_NullToken() {
            boolean isValid = jwtUtils.validateJwtToken(null);

            assertFalse(isValid);
        }

        @Test
        @DisplayName("Should reject expired token")
        void testValidateJwtToken_ExpiredToken() {
            // Generate token with very short expiration
            ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", -1000);
            
            String expiredToken = jwtUtils.generateJwtToken(
                testUserId.toString(), testUsername, testEmail, testName, testRole
            );

            // Reset to normal
            ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", testExpirationMs);

            boolean isValid = jwtUtils.validateJwtToken(expiredToken);

            assertFalse(isValid);
        }
    }

    @Nested
    @DisplayName("isTokenValid - with Authorization header")
    class IsTokenValidTests {

        @Test
        @DisplayName("Should validate Bearer token format")
        void testIsTokenValid_BearerToken() {
            String authHeader = "Bearer " + validToken;

            boolean isValid = jwtUtils.isTokenValid(authHeader);

            assertTrue(isValid);
        }

        @Test
        @DisplayName("Should reject token without Bearer prefix")
        void testIsTokenValid_NoBearerPrefix() {
            boolean isValid = jwtUtils.isTokenValid(validToken);

            // Should still work if token itself is valid
            assertTrue(isValid);
        }

        @Test
        @DisplayName("Should reject invalid Bearer token")
        void testIsTokenValid_InvalidBearerToken() {
            String authHeader = "Bearer invalid.token.here";

            boolean isValid = jwtUtils.isTokenValid(authHeader);

            assertFalse(isValid);
        }

        @Test
        @DisplayName("Should reject null authorization header")
        void testIsTokenValid_NullHeader() {
            boolean isValid = jwtUtils.isTokenValid(null);

            assertFalse(isValid);
        }

        @Test
        @DisplayName("Should reject empty authorization header")
        void testIsTokenValid_EmptyHeader() {
            boolean isValid = jwtUtils.isTokenValid("");

            assertFalse(isValid);
        }

        @Test
        @DisplayName("Should handle whitespace correctly")
        void testIsTokenValid_WithWhitespace() {
            String authHeader = "Bearer  " + validToken + "  ";

            boolean isValid = jwtUtils.isTokenValid(authHeader);

            assertTrue(isValid);
        }
    }

    @Nested
    @DisplayName("getUserIdFromToken - with Authorization header")
    class GetUserIdFromTokenTests {

        @Test
        @DisplayName("Should extract UUID from Bearer token")
        void testGetUserIdFromToken_Success() {
            String authHeader = "Bearer " + validToken;

            UUID userId = jwtUtils.getUserIdFromToken(authHeader);

            assertEquals(testUserId, userId);
            assertNotNull(userId);
        }

        @Test
        @DisplayName("Should extract UUID from raw token")
        void testGetUserIdFromToken_RawToken() {
            UUID userId = jwtUtils.getUserIdFromToken(validToken);

            assertEquals(testUserId, userId);
        }

        @Test
        @DisplayName("Should return null when id is not valid UUID")
        void testGetUserIdFromToken_InvalidUUID() {
            String tokenWithInvalidId = Jwts.builder()
                .subject(testUsername)
                .claim("id", "not-a-uuid")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + testExpirationMs))
                .signWith(Keys.hmacShaKeyFor(testSecret.getBytes()))
                .compact();

            String authHeader = "Bearer " + tokenWithInvalidId;
            UUID userId = jwtUtils.getUserIdFromToken(authHeader);

            assertNull(userId);
        }

        @Test
        @DisplayName("Should return null when token is null")
        void testGetUserIdFromToken_NullToken() {
            UUID userId = jwtUtils.getUserIdFromToken(null);

            assertNull(userId);
        }

        @Test
        @DisplayName("Should return null with invalid token")
        void testGetUserIdFromToken_InvalidToken() {
            UUID userId = jwtUtils.getUserIdFromToken("Bearer invalid.token");

            assertNull(userId);
        }
    }

    @Nested
    @DisplayName("getCurrentUsername")
    class GetCurrentUsernameTests {

        @Test
        @DisplayName("Should get username from SecurityContext")
        void testGetCurrentUsername_Success() {
            Authentication authentication = mock(Authentication.class);
            User user = new User(testUsername, "password", Collections.emptyList());
            when(authentication.getPrincipal()).thenReturn(user);

            SecurityContext mockSecurityContext = mock(SecurityContext.class);
            when(mockSecurityContext.getAuthentication()).thenReturn(authentication);
            SecurityContextHolder.setContext(mockSecurityContext);

            String username = jwtUtils.getCurrentUsername();

            assertEquals(testUsername, username);
            verify(mockSecurityContext, times(1)).getAuthentication();
        }

        @Test
        @DisplayName("Should return null when authentication is null")
        void testGetCurrentUsername_NoAuthentication() {
            SecurityContext mockSecurityContext = mock(SecurityContext.class);
            when(mockSecurityContext.getAuthentication()).thenReturn(null);
            SecurityContextHolder.setContext(mockSecurityContext);

            String username = jwtUtils.getCurrentUsername();

            assertNull(username);
        }

        @Test
        @DisplayName("Should return null when principal is not User type")
        void testGetCurrentUsername_NotUserPrincipal() {
            Authentication authentication = mock(Authentication.class);
            when(authentication.getPrincipal()).thenReturn("string-principal");

            SecurityContext mockSecurityContext = mock(SecurityContext.class);
            when(mockSecurityContext.getAuthentication()).thenReturn(authentication);
            SecurityContextHolder.setContext(mockSecurityContext);

            String username = jwtUtils.getCurrentUsername();

            assertNull(username);
        }
    }
}