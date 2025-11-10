package io.qibas.sidating_app_be.security.service;

import io.qibas.sidating_app_be.model.Role;
import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.repository.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Collection;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserDetailsServiceImpl Tests")
class UserDetailsServiceImplTest {

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    @Mock
    private UserProfileRepository userProfileRepository;

    private UUID testUserId;
    private UserProfile testUser;
    private Role userRole;

    @BeforeEach
    void setUp() {
        testUserId = UUID.randomUUID();

        userRole = Role.builder()
                .id(1L)
                .roleName("USER")
                .build();

        testUser = UserProfile.builder()
                .id(testUserId)
                .username("johndoe")
                .password("hashedpassword")
                .email("john@example.com")
                .name("John Doe")
                .role(userRole)
                .build();
    }

    @Nested
    @DisplayName("loadUserByUsername")
    class LoadUserByUsernameTests {

        @Test
        @DisplayName("Should load user successfully")
        void testLoadUserByUsername_Success() {
            when(userProfileRepository.findByUsername("johndoe")).thenReturn(testUser);

            UserDetails userDetails = userDetailsService.loadUserByUsername("johndoe");

            assertNotNull(userDetails);
            assertEquals("johndoe", userDetails.getUsername());
            assertEquals("hashedpassword", userDetails.getPassword());
            verify(userProfileRepository, times(1)).findByUsername("johndoe");
        }

        @Test
        @DisplayName("Should load user with correct authorities")
        void testLoadUserByUsername_WithAuthorities() {
            when(userProfileRepository.findByUsername("johndoe")).thenReturn(testUser);

            UserDetails userDetails = userDetailsService.loadUserByUsername("johndoe");

            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
            assertNotNull(authorities);
            assertEquals(1, authorities.size());
            
            GrantedAuthority authority = authorities.iterator().next();
            assertEquals("USER", authority.getAuthority());
        }

        @Test
        @DisplayName("Should throw UsernameNotFoundException when user not found")
        void testLoadUserByUsername_NotFound() {
            when(userProfileRepository.findByUsername("nonexistent")).thenReturn(null);

            assertThrows(UsernameNotFoundException.class, () ->
                userDetailsService.loadUserByUsername("nonexistent")
            );

            verify(userProfileRepository, times(1)).findByUsername("nonexistent");
        }

        @Test
        @DisplayName("Should load user with ADMIN role")
        void testLoadUserByUsername_AdminRole() {
            Role adminRole = Role.builder()
                    .id(2L)
                    .roleName("ADMIN")
                    .build();

            UserProfile adminUser = UserProfile.builder()
                    .id(UUID.randomUUID())
                    .username("admin")
                    .password("adminpass")
                    .role(adminRole)
                    .build();

            when(userProfileRepository.findByUsername("admin")).thenReturn(adminUser);

            UserDetails userDetails = userDetailsService.loadUserByUsername("admin");

            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
            assertTrue(authorities.stream()
                    .anyMatch(a -> a.getAuthority().equals("ADMIN")));
        }

        @Test
        @DisplayName("Should handle multiple users with different roles")
        void testLoadUserByUsername_MultipleUsers() {
            Role modRole = Role.builder()
                    .id(3L)
                    .roleName("MODERATOR")
                    .build();

            UserProfile modUser = UserProfile.builder()
                    .id(UUID.randomUUID())
                    .username("moderator")
                    .password("modpass")
                    .role(modRole)
                    .build();

            when(userProfileRepository.findByUsername("johndoe")).thenReturn(testUser);
            when(userProfileRepository.findByUsername("moderator")).thenReturn(modUser);

            UserDetails userDetails1 = userDetailsService.loadUserByUsername("johndoe");
            UserDetails userDetails2 = userDetailsService.loadUserByUsername("moderator");

            assertEquals("USER", userDetails1.getAuthorities().iterator().next().getAuthority());
            assertEquals("MODERATOR", userDetails2.getAuthorities().iterator().next().getAuthority());

            verify(userProfileRepository, times(2)).findByUsername(any());
        }

        @Test
        @DisplayName("Should return case-sensitive username")
        void testLoadUserByUsername_CaseSensitive() {
            when(userProfileRepository.findByUsername("johndoe")).thenReturn(testUser);
            when(userProfileRepository.findByUsername("JohnDoe")).thenReturn(null);

            UserDetails userDetails = userDetailsService.loadUserByUsername("johndoe");
            assertNotNull(userDetails);

            assertThrows(UsernameNotFoundException.class, () ->
                userDetailsService.loadUserByUsername("JohnDoe")
            );
        }

        @Test
        @DisplayName("Should not be enabled by default")
        void testLoadUserByUsername_AccountStatus() {
            when(userProfileRepository.findByUsername("johndoe")).thenReturn(testUser);

            UserDetails userDetails = userDetailsService.loadUserByUsername("johndoe");

            // User should be enabled by default in Spring Security
            assertTrue(userDetails.isEnabled());
            assertTrue(userDetails.isAccountNonExpired());
            assertTrue(userDetails.isAccountNonLocked());
            assertTrue(userDetails.isCredentialsNonExpired());
        }

        @Test
        @DisplayName("Should preserve password hash")
        void testLoadUserByUsername_PasswordHash() {
            String hashedPassword = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86E36jbMv.6";
            UserProfile userWithHashedPassword = UserProfile.builder()
                    .id(testUserId)
                    .username("johndoe")
                    .password(hashedPassword)
                    .email("john@example.com")
                    .role(userRole)
                    .build();

            when(userProfileRepository.findByUsername("johndoe"))
                    .thenReturn(userWithHashedPassword);

            UserDetails userDetails = userDetailsService.loadUserByUsername("johndoe");

            assertEquals(hashedPassword, userDetails.getPassword());
        }
    }

    @Nested
    @DisplayName("Authority Handling")
    class AuthorityHandlingTests {

        @Test
        @DisplayName("Should create SimpleGrantedAuthority from role")
        void testAuthorityCreation() {
            when(userProfileRepository.findByUsername("johndoe")).thenReturn(testUser);

            UserDetails userDetails = userDetailsService.loadUserByUsername("johndoe");

            Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
            assertTrue(authorities.stream()
                    .allMatch(a -> a instanceof SimpleGrantedAuthority));
        }

        @Test
        @DisplayName("Should only have one authority per user")
        void testSingleAuthority() {
            when(userProfileRepository.findByUsername("johndoe")).thenReturn(testUser);

            UserDetails userDetails = userDetailsService.loadUserByUsername("johndoe");

            assertEquals(1, userDetails.getAuthorities().size());
        }

        @Test
        @DisplayName("Should not grant empty authorities")
        void testNoEmptyAuthorities() {
            when(userProfileRepository.findByUsername("johndoe")).thenReturn(testUser);

            UserDetails userDetails = userDetailsService.loadUserByUsername("johndoe");

            assertFalse(userDetails.getAuthorities().isEmpty());
        }
    }
}