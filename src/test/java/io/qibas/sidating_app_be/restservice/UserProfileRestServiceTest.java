package io.qibas.sidating_app_be.restservice;

import io.qibas.sidating_app_be.model.Role;
import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.repository.RoleRepository;
import io.qibas.sidating_app_be.repository.UserProfileRepository;
import io.qibas.sidating_app_be.restdto.request.userprofile.AddUserProfileRequestDTO;
import io.qibas.sidating_app_be.restdto.request.userprofile.UpdateUserProfileRequestDTO;
import io.qibas.sidating_app_be.restdto.response.userprofile.UserProfileResponseDTO;
import io.qibas.sidating_app_be.restservice.UserProfileRestServiceImpl;
import io.qibas.sidating_app_be.security.jwt.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserProfileRestServiceTest {

    @Mock
    private UserProfileRepository userProfileRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private UserProfileRestServiceImpl userProfileRestService;

    private UUID testUserId;
    private UserProfile testUserProfile;
    private UserProfile adminUser;
    private Role userRole;
    private Role adminRole;
    private AddUserProfileRequestDTO testAddRequest;
    private UpdateUserProfileRequestDTO testUpdateRequest;

    @BeforeEach
    void setUp() {
        testUserId = UUID.randomUUID();

        // Setup roles
        userRole = new Role();
        userRole.setId(1L);
        userRole.setRoleName("User");

        adminRole = new Role();
        adminRole.setId(2L);
        adminRole.setRoleName("Admin");

        // Setup admin user
        adminUser = UserProfile.builder()
                .id(UUID.randomUUID())
                .username("admin")
                .name("Admin User")
                .role(adminRole)
                .build();

        // Setup test user profile
        testUserProfile = UserProfile.builder()
                .id(testUserId)
                .username("testuser")
                .name("John Doe")
                .nickname("johndoe")
                .birthdate(LocalDate.of(1995, 5, 15))
                .hobbies("Reading, Gaming")
                .gender("Male")
                .location("Jakarta")
                .bio("Software Developer")
                .email("john@example.com")
                .phoneNumber("08123456789")
                .interests("Technology, Sports")
                .role(userRole)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .isActive(true)
                .build();

        // Setup test add request
        testAddRequest = new AddUserProfileRequestDTO();
        testAddRequest.setUsername("newuser");
        testAddRequest.setPassword("password123");
        testAddRequest.setRoleName("User");
        testAddRequest.setName("New User");
        testAddRequest.setNickname("newuser");
        testAddRequest.setBirthdate(LocalDate.of(1995, 5, 15));
        testAddRequest.setHobbies(Arrays.asList("Reading", "Gaming"));
        testAddRequest.setGender("Male");
        testAddRequest.setLocation("Jakarta");
        testAddRequest.setBio("Software Developer");
        testAddRequest.setEmail("newuser@example.com");
        testAddRequest.setPhoneNumber("08123456789");
        testAddRequest.setInterests(Arrays.asList("Technology", "Sports"));
        testAddRequest.setActive(true);

        // Setup test update request
        testUpdateRequest = new UpdateUserProfileRequestDTO();
        testUpdateRequest.setId(testUserId);
        testUpdateRequest.setUsername("testuser");
        testUpdateRequest.setPassword("password123");
        testUpdateRequest.setRoleName("User");
        testUpdateRequest.setName("John Doe Updated");
        testUpdateRequest.setNickname("johndoe_updated");
        testUpdateRequest.setBirthdate(LocalDate.of(1995, 5, 15));
        testUpdateRequest.setHobbies(Arrays.asList("Reading", "Gaming", "Cooking"));
        testUpdateRequest.setGender("Male");
        testUpdateRequest.setLocation("Bandung");
        testUpdateRequest.setBio("Senior Software Developer");
        testUpdateRequest.setEmail("john.updated@example.com");
        testUpdateRequest.setPhoneNumber("08123456789");
        testUpdateRequest.setInterests(Arrays.asList("Technology", "Sports", "Music"));
        testUpdateRequest.setActive(true);
    }

    // ========== CREATE USER PROFILE TESTS ==========
    @Test
    void createUserProfile_Success() {
        when(userProfileRepository.findByUsername("newuser")).thenReturn(null);
        when(roleRepository.findByRoleName("User")).thenReturn(Optional.of(userRole));
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(testUserProfile);

        UserProfileResponseDTO result = userProfileRestService.createUserProfile(testAddRequest);

        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void createUserProfile_UsernameExists() {
        when(userProfileRepository.findByUsername("newuser")).thenReturn(testUserProfile);

        UserProfileResponseDTO result = userProfileRestService.createUserProfile(testAddRequest);

        assertNull(result);
        verify(userProfileRepository, never()).save(any(UserProfile.class));
    }

    // ========== GET ALL USER PROFILE TESTS ==========
    @Test
    void getAllUserProfile_Success() {
        when(jwtUtils.getCurrentUsername()).thenReturn("admin");
        when(userProfileRepository.findByUsername("admin")).thenReturn(adminUser);
        when(userProfileRepository.findAll()).thenReturn(Arrays.asList(testUserProfile));

        List<UserProfileResponseDTO> result = userProfileRestService.getAllUserProfile();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
        verify(userProfileRepository, times(1)).findAll();
    }

    @Test
    void getAllUserProfile_SecurityException() {
        when(jwtUtils.getCurrentUsername()).thenReturn("testuser");
        when(userProfileRepository.findByUsername("testuser")).thenReturn(testUserProfile);

        assertThrows(SecurityException.class, () -> {
            userProfileRestService.getAllUserProfile();
        });

        verify(userProfileRepository, never()).findAll();
    }

    // ========== SEARCH USER PROFILES TESTS ==========
    @Test
    void searchUserProfilesByName_Success() {
        String searchTerm = "John";
        when(userProfileRepository.findByNameContainingIgnoreCaseAndIsActiveTrueAndDeletedAtIsNull(searchTerm)).thenReturn(Arrays.asList(testUserProfile));

        List<UserProfileResponseDTO> result = userProfileRestService.searchUserProfileByName(searchTerm);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
        verify(userProfileRepository, times(1)).findByNameContainingIgnoreCaseAndIsActiveTrueAndDeletedAtIsNull(searchTerm);
    }

    @Test
    void searchUserProfilesByName_EmptySearchTerm() {
        when(userProfileRepository.findAll()).thenReturn(Arrays.asList(testUserProfile));

        List<UserProfileResponseDTO> result = userProfileRestService.searchUserProfileByName("");

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(userProfileRepository, times(1)).findAll();
        verify(userProfileRepository, never()).findByNameContainingIgnoreCaseAndIsActiveTrueAndDeletedAtIsNull(anyString());
    }

    // ========== GET USER PROFILE BY ID TESTS ==========
    @Test
    void getUserProfile_Success() {
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(testUserProfile));
        when(jwtUtils.getCurrentUsername()).thenReturn("testuser");
        when(userProfileRepository.findByUsername("testuser")).thenReturn(testUserProfile);

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertEquals(testUserId, result.getId());
        assertEquals("John Doe", result.getName());
        verify(userProfileRepository, times(1)).findById(testUserId);
    }

    @Test
    void getUserProfile_NotFound() {
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.empty());

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNull(result);
        verify(userProfileRepository, times(1)).findById(testUserId);
    }

    @Test
    void getUserProfile_SecurityException() {
        UUID otherUserId = UUID.randomUUID();
        when(userProfileRepository.findById(otherUserId)).thenReturn(Optional.of(testUserProfile));
        when(jwtUtils.getCurrentUsername()).thenReturn("testuser");
        when(userProfileRepository.findByUsername("testuser")).thenReturn(testUserProfile);

        assertThrows(SecurityException.class, () -> {
            userProfileRestService.getUserProfile(otherUserId);
        });
    }

    // ========== UPDATE USER PROFILE TESTS ==========
    @Test
    void updateUserProfile_Success() {
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(testUserProfile));
        when(jwtUtils.getCurrentUsername()).thenReturn("testuser");
        when(userProfileRepository.findByUsername("testuser")).thenReturn(testUserProfile);
        when(roleRepository.findByRoleName("User")).thenReturn(Optional.of(userRole));
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(testUserProfile);

        UserProfileResponseDTO result = userProfileRestService.updateUserProfile(testUpdateRequest);

        assertNotNull(result);
        verify(userProfileRepository, times(1)).findById(testUserId);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void updateUserProfile_NotFound() {
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.empty());

        UserProfileResponseDTO result = userProfileRestService.updateUserProfile(testUpdateRequest);

        assertNull(result);
        verify(userProfileRepository, times(1)).findById(testUserId);
        verify(userProfileRepository, never()).save(any(UserProfile.class));
    }

    // ========== DELETE USER PROFILE TESTS ==========
    @Test
    void deleteUserProfile_Success() {
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(testUserProfile));
        when(jwtUtils.getCurrentUsername()).thenReturn("admin");
        when(userProfileRepository.findByUsername("admin")).thenReturn(adminUser);
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(testUserProfile);

        UserProfileResponseDTO result = userProfileRestService.deleteUserProfile(testUserId);

        assertNotNull(result);
        assertEquals(testUserId, result.getId());
        verify(userProfileRepository, times(1)).findById(testUserId);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void deleteUserProfile_NotFound() {
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.empty());

        UserProfileResponseDTO result = userProfileRestService.deleteUserProfile(testUserId);

        assertNull(result);
        verify(userProfileRepository, times(1)).findById(testUserId);
        verify(userProfileRepository, never()).save(any(UserProfile.class));
    }

    @Test
    void deleteUserProfile_SecurityException() {
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(testUserProfile));
        when(jwtUtils.getCurrentUsername()).thenReturn("testuser");
        when(userProfileRepository.findByUsername("testuser")).thenReturn(testUserProfile);

        assertThrows(SecurityException.class, () -> {
            userProfileRestService.deleteUserProfile(testUserId);
        });

        verify(userProfileRepository, never()).save(any(UserProfile.class));
    }
}