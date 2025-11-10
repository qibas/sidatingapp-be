package io.qibas.sidating_app_be.restcontroller;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.qibas.sidating_app_be.model.Role;
import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.repository.UserProfileRepository;
import io.qibas.sidating_app_be.restdto.request.security.LoginJwtRequestDTO;
import io.qibas.sidating_app_be.restdto.response.BaseResponseDTO;
import io.qibas.sidating_app_be.restdto.response.security.LoginJwtResponseDTO;
import io.qibas.sidating_app_be.security.jwt.JwtUtils;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthRestController Tests")
class AuthRestControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @InjectMocks
    private AuthRestController authRestController;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserProfileRepository userRepository;

    private UUID testUserId;
    private UserProfile testUser;
    private LoginJwtRequestDTO validLoginRequest;
    private String validToken;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authRestController).build();
        objectMapper = new ObjectMapper();

        testUserId = UUID.randomUUID();
        validToken = "valid.jwt.token";

        Role userRole = Role.builder()
                .id(1L)
                .roleName("USER")
                .build();

        testUser = UserProfile.builder()
                .id(testUserId)
                .username("johndoe")
                .email("john@example.com")
                .name("John Doe")
                .nickname("johnn")
                .password("hashedpassword")
                .role(userRole)
                .build();

        validLoginRequest = new LoginJwtRequestDTO();
        validLoginRequest.setUsername("johndoe");
        validLoginRequest.setPassword("password123");
    }

    @Nested
    @DisplayName("POST /api/auth/login")
    class LoginTests {

        @Test
        @DisplayName("Should login successfully and return JWT token")
        void testLogin_Success() throws Exception {
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(null); // Mock successful auth
            when(userRepository.findByUsername("johndoe")).thenReturn(testUser);
            when(jwtUtils.generateJwtToken(
                    testUserId.toString(),
                    testUser.getUsername(),
                    testUser.getEmail(),
                    testUser.getName(),
                    "USER"
            )).thenReturn(validToken);

            mockMvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(validLoginRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(200))
                    .andExpect(jsonPath("$.message").value("Login Berhasil"))
                    .andExpect(jsonPath("$.data.token").value(validToken))
                    .andExpect(jsonPath("$.data.id").value(testUserId.toString()))
                    .andExpect(jsonPath("$.data.username").value("johndoe"))
                    .andExpect(jsonPath("$.data.email").value("john@example.com"))
                    .andExpect(jsonPath("$.data.name").value("John Doe"))
                    .andExpect(jsonPath("$.data.nickname").value("johnn"))
                    .andExpect(jsonPath("$.data.roleName").value("USER"));

            verify(authenticationManager, times(1)).authenticate(any());
            verify(userRepository, times(1)).findByUsername("johndoe");
            verify(jwtUtils, times(1)).generateJwtToken(any(), any(), any(), any(), any());
        }

        @Test
        @DisplayName("Should return 401 for invalid username")
        void testLogin_InvalidUsername() throws Exception {
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenThrow(new BadCredentialsException("Invalid credentials"));

            mockMvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(validLoginRequest)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.status").value(401))
                    .andExpect(jsonPath("$.message").value("Username atau Password salah!"));
                    

            verify(authenticationManager, times(1)).authenticate(any());
            verify(userRepository, never()).findByUsername(any());
            verify(jwtUtils, never()).generateJwtToken(any(), any(), any(), any(), any());
        }

        @Test
        @DisplayName("Should return 401 for invalid password")
        void testLogin_InvalidPassword() throws Exception {
            LoginJwtRequestDTO invalidRequest = new LoginJwtRequestDTO();
            invalidRequest.setUsername("johndoe");
            invalidRequest.setPassword("wrongpassword");

            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenThrow(new BadCredentialsException("Bad credentials"));

            mockMvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(invalidRequest)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.status").value(401))
                    .andExpect(jsonPath("$.message").value("Username atau Password salah!"));

            verify(authenticationManager, times(1)).authenticate(any());
        }

        @Test
        @DisplayName("Should return 401 for user not found")
        void testLogin_UserNotFound() throws Exception {
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(null);
            when(userRepository.findByUsername("nonexistent")).thenReturn(null);

            LoginJwtRequestDTO notFoundRequest = new LoginJwtRequestDTO();
            notFoundRequest.setUsername("nonexistent");
            notFoundRequest.setPassword("password123");

            mockMvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(notFoundRequest)))
                    .andExpect(status().isInternalServerError());

            verify(userRepository, times(1)).findByUsername("nonexistent");
        }

        @Test
        @DisplayName("Should reject null username")
        void testLogin_NullUsername() throws Exception {
            LoginJwtRequestDTO invalidRequest = new LoginJwtRequestDTO();
            invalidRequest.setUsername(null);
            invalidRequest.setPassword("password123");

            mockMvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(invalidRequest)))
                    .andExpect(status().isBadRequest());

            verify(authenticationManager, never()).authenticate(any());
        }

        @Test
        @DisplayName("Should reject null password")
        void testLogin_NullPassword() throws Exception {
            LoginJwtRequestDTO invalidRequest = new LoginJwtRequestDTO();
            invalidRequest.setUsername("johndoe");
            invalidRequest.setPassword(null);

            mockMvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(invalidRequest)))
                    .andExpect(status().isBadRequest());

            verify(authenticationManager, never()).authenticate(any());
        }

        @Test
        @DisplayName("Should handle authentication exception")
        void testLogin_AuthenticationException() throws Exception {
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenThrow(new RuntimeException("Authentication failed"));

            mockMvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(validLoginRequest)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value("Username atau Password salah!"));
        }

        @Test
        @DisplayName("Should return complete user info in response")
        void testLogin_CompleteUserInfo() throws Exception {
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(null);
            when(userRepository.findByUsername("johndoe")).thenReturn(testUser);
            when(jwtUtils.generateJwtToken(any(), any(), any(), any(), any()))
                    .thenReturn(validToken);

            mockMvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(validLoginRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data").exists())
                    .andExpect(jsonPath("$.data.token").exists())
                    .andExpect(jsonPath("$.data.id").exists())
                    .andExpect(jsonPath("$.data.username").exists())
                    .andExpect(jsonPath("$.data.email").exists())
                    .andExpect(jsonPath("$.data.name").exists())
                    .andExpect(jsonPath("$.data.roleName").exists())
                    .andExpect(jsonPath("$.data.nickname").exists());
        }
    }

    @Nested
    @DisplayName("Error Handling")
    class ErrorHandlingTests {

        @Test
        @DisplayName("Should return timestamp in response")
        void testLogin_ResponseTimestamp() throws Exception {
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenThrow(new BadCredentialsException("Invalid"));

            mockMvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(validLoginRequest)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.timestamp").exists())
                    .andExpect(jsonPath("$.timestamp").isNumber());
        }

        @Test
        @DisplayName("Should consistently handle multiple login attempts")
        void testLogin_MultipleAttempts() throws Exception {
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenThrow(new BadCredentialsException("Invalid"));

            // First attempt
            mockMvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(validLoginRequest)))
                    .andExpect(status().isUnauthorized());

            // Second attempt
            mockMvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(validLoginRequest)))
                    .andExpect(status().isUnauthorized());

            verify(authenticationManager, times(2)).authenticate(any());
        }
    }
}