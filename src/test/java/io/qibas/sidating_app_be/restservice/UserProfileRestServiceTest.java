package io.qibas.sidating_app_be.restservice;

import io.qibas.sidating_app_be.model.Post;
import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.repository.UserProfileRepository;
import io.qibas.sidating_app_be.restdto.request.userprofile.AddUserProfileRequestDTO;
import io.qibas.sidating_app_be.restdto.request.userprofile.UpdateUserProfileRequestDTO;
import io.qibas.sidating_app_be.restdto.response.userprofile.UserProfileResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserProfileRestServiceTest {

    @Mock
    private UserProfileRepository userProfileRepository;

    @InjectMocks
    private UserProfileRestServiceImpl userProfileRestService;

    private UUID testUserId;
    private UserProfile testUserProfile;
    private AddUserProfileRequestDTO addRequest;
    private UpdateUserProfileRequestDTO updateRequest;

    @BeforeEach
    void setUp() {
        testUserId = UUID.randomUUID();

        testUserProfile = UserProfile.builder()
                .id(testUserId)
                .name("John Doe")
                .nickname("johndoe")
                .birthdate(LocalDate.of(1995, 5, 15))
                .hobbies("Reading, Gaming")
                .gender("Male")
                .location("Jakarta")
                .bio("Test bio")
                .email("john@example.com")
                .phoneNumber("081234567890")
                .interests("Technology, Sports")
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        addRequest = new AddUserProfileRequestDTO();
        addRequest.setName("John Doe");
        addRequest.setNickname("johndoe");
        addRequest.setBirthdate(LocalDate.of(1995, 5, 15));
        addRequest.setHobbies(Arrays.asList("Reading", "Gaming"));
        addRequest.setGender("Male");
        addRequest.setLocation("Jakarta");
        addRequest.setBio("Test bio");
        addRequest.setEmail("john@example.com");
        addRequest.setPhoneNumber("081234567890");
        addRequest.setInterests(Arrays.asList("Technology", "Sports"));

        updateRequest = new UpdateUserProfileRequestDTO();
        updateRequest.setId(testUserId);
        updateRequest.setName("John Updated");
        updateRequest.setNickname("johnupdated");
        updateRequest.setBirthdate(LocalDate.of(1995, 5, 15));
        updateRequest.setHobbies(Arrays.asList("Reading", "Coding"));
        updateRequest.setGender("Male");
        updateRequest.setLocation("Bandung");
        updateRequest.setBio("Updated bio");
        updateRequest.setEmail("johnupdated@example.com");
        updateRequest.setPhoneNumber("089876543210");
        updateRequest.setInterests(Arrays.asList("Technology", "Music"));
        updateRequest.setActive(true);
    }

    @Test
    void testCreateUserProfile_Success() {
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(testUserProfile);

        UserProfileResponseDTO result = userProfileRestService.createUserProfile(addRequest);

        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        assertEquals("johndoe", result.getNickname());
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void testCreateUserProfile_WithNullHobbies() {
        addRequest.setHobbies(null);
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(testUserProfile);

        UserProfileResponseDTO result = userProfileRestService.createUserProfile(addRequest);

        assertNotNull(result);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void testCreateUserProfile_WithEmptyHobbies() {
        addRequest.setHobbies(new ArrayList<>());
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(testUserProfile);

        UserProfileResponseDTO result = userProfileRestService.createUserProfile(addRequest);

        assertNotNull(result);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void testGetAllUserProfile_Success() {
        List<UserProfile> profiles = Arrays.asList(testUserProfile);
        when(userProfileRepository.findAllActive()).thenReturn(profiles);

        List<UserProfileResponseDTO> result = userProfileRestService.getAllUserProfile();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
        verify(userProfileRepository, times(1)).findAllActive();
    }

    @Test
    void testGetAllUserProfile_EmptyList() {
        when(userProfileRepository.findAllActive()).thenReturn(new ArrayList<>());

        List<UserProfileResponseDTO> result = userProfileRestService.getAllUserProfile();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testSearchUserProfileByName_WithSearchTerm() {
        List<UserProfile> profiles = Arrays.asList(testUserProfile);
        when(userProfileRepository.findByNameContainingIgnoreCaseAndIsActiveTrueAndDeletedAtIsNull("John"))
                .thenReturn(profiles);

        List<UserProfileResponseDTO> result = userProfileRestService.searchUserProfileByName("John");

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(userProfileRepository, times(1))
                .findByNameContainingIgnoreCaseAndIsActiveTrueAndDeletedAtIsNull("John");
    }

    @Test
    void testSearchUserProfileByName_WithEmptyString() {
        List<UserProfile> profiles = Arrays.asList(testUserProfile);
        when(userProfileRepository.findAllActive()).thenReturn(profiles);

        List<UserProfileResponseDTO> result = userProfileRestService.searchUserProfileByName("");

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(userProfileRepository, times(1)).findAllActive();
    }

    @Test
    void testSearchUserProfileByName_WithNull() {
        List<UserProfile> profiles = Arrays.asList(testUserProfile);
        when(userProfileRepository.findAllActive()).thenReturn(profiles);

        List<UserProfileResponseDTO> result = userProfileRestService.searchUserProfileByName(null);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(userProfileRepository, times(1)).findAllActive();
    }

    @Test
    void testSearchUserProfileByName_WithWhitespace() {
        List<UserProfile> profiles = Arrays.asList(testUserProfile);
        when(userProfileRepository.findAllActive()).thenReturn(profiles);

        List<UserProfileResponseDTO> result = userProfileRestService.searchUserProfileByName("   ");

        assertNotNull(result);
        verify(userProfileRepository, times(1)).findAllActive();
    }

    @Test
    void testGetUserProfile_Success() {
        when(userProfileRepository.findActiveById(testUserId)).thenReturn(Optional.of(testUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertEquals(testUserId, result.getId());
        assertEquals("John Doe", result.getName());
        verify(userProfileRepository, times(1)).findActiveById(testUserId);
    }

    @Test
    void testGetUserProfile_NotFound() {
        when(userProfileRepository.findActiveById(testUserId)).thenReturn(Optional.empty());

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNull(result);
        verify(userProfileRepository, times(1)).findActiveById(testUserId);
    }

    @Test
    void testUpdateUserProfile_Success() {
        when(userProfileRepository.findActiveById(testUserId)).thenReturn(Optional.of(testUserProfile));
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(testUserProfile);

        UserProfileResponseDTO result = userProfileRestService.updateUserProfile(updateRequest);

        assertNotNull(result);
        verify(userProfileRepository, times(1)).findActiveById(testUserId);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void testUpdateUserProfile_NotFound() {
        when(userProfileRepository.findActiveById(testUserId)).thenReturn(Optional.empty());

        UserProfileResponseDTO result = userProfileRestService.updateUserProfile(updateRequest);

        assertNull(result);
        verify(userProfileRepository, times(1)).findActiveById(testUserId);
        verify(userProfileRepository, never()).save(any(UserProfile.class));
    }

    @Test
    void testDeleteUserProfile_Success() {
        when(userProfileRepository.findActiveById(testUserId)).thenReturn(Optional.of(testUserProfile));
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(testUserProfile);

        UserProfileResponseDTO result = userProfileRestService.deleteUserProfile(testUserId);

        assertNotNull(result);
        verify(userProfileRepository, times(1)).findActiveById(testUserId);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void testDeleteUserProfile_WithPosts() {
        Post post1 = Post.builder().id(UUID.randomUUID()).isActive(true).build();
        Post post2 = Post.builder().id(UUID.randomUUID()).isActive(true).build();
        List<Post> posts = Arrays.asList(post1, post2);
        testUserProfile.setPosts(posts);

        when(userProfileRepository.findActiveById(testUserId)).thenReturn(Optional.of(testUserProfile));
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(testUserProfile);

        UserProfileResponseDTO result = userProfileRestService.deleteUserProfile(testUserId);

        assertNotNull(result);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void testDeleteUserProfile_NotFound() {
        when(userProfileRepository.findActiveById(testUserId)).thenReturn(Optional.empty());

        UserProfileResponseDTO result = userProfileRestService.deleteUserProfile(testUserId);

        assertNull(result);
        verify(userProfileRepository, times(1)).findActiveById(testUserId);
        verify(userProfileRepository, never()).save(any(UserProfile.class));
    }

    @Test
    void testConvertToUserProfileResponseDTO_Age18to25() {
        testUserProfile.setBirthdate(LocalDate.now().minusYears(20));
        when(userProfileRepository.findActiveById(testUserId)).thenReturn(Optional.of(testUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertEquals("18-25", result.getAgeGroup());
        assertEquals(20, result.getAge());
    }

    @Test
    void testConvertToUserProfileResponseDTO_Age26to35() {
        testUserProfile.setBirthdate(LocalDate.now().minusYears(30));
        when(userProfileRepository.findActiveById(testUserId)).thenReturn(Optional.of(testUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertEquals("26-35", result.getAgeGroup());
        assertEquals(30, result.getAge());
    }

    @Test
    void testConvertToUserProfileResponseDTO_Age36to45() {
        testUserProfile.setBirthdate(LocalDate.now().minusYears(40));
        when(userProfileRepository.findActiveById(testUserId)).thenReturn(Optional.of(testUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertEquals("36-45", result.getAgeGroup());
        assertEquals(40, result.getAge());
    }

    @Test
    void testConvertToUserProfileResponseDTO_AgeOver45() {
        testUserProfile.setBirthdate(LocalDate.now().minusYears(50));
        when(userProfileRepository.findActiveById(testUserId)).thenReturn(Optional.of(testUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertEquals("45+", result.getAgeGroup());
        assertEquals(50, result.getAge());
    }

    @Test
    void testConvertToUserProfileResponseDTO_AgeUnder18() {
        testUserProfile.setBirthdate(LocalDate.now().minusYears(15));
        when(userProfileRepository.findActiveById(testUserId)).thenReturn(Optional.of(testUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertEquals("Under 18", result.getAgeGroup());
        assertEquals(15, result.getAge());
    }

    @Test
    void testConvertToUserProfileResponseDTO_NullBirthdate() {
        testUserProfile.setBirthdate(null);
        when(userProfileRepository.findActiveById(testUserId)).thenReturn(Optional.of(testUserProfile));

        UserProfileResponseDTO result = userProfileRestService.getUserProfile(testUserId);

        assertNotNull(result);
        assertNull(result.getAge());
        assertNull(result.getAgeGroup());
    }

    @Test
    void testConvertListToString_NullList() {
        addRequest.setHobbies(null);
        addRequest.setInterests(null);
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(testUserProfile);

        UserProfileResponseDTO result = userProfileRestService.createUserProfile(addRequest);

        assertNotNull(result);
    }

    @Test
    void testConvertListToString_EmptyList() {
        addRequest.setHobbies(new ArrayList<>());
        addRequest.setInterests(new ArrayList<>());
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(testUserProfile);

        UserProfileResponseDTO result = userProfileRestService.createUserProfile(addRequest);

        assertNotNull(result);
    }

    @Test
    void testConvertListToString_ValidList() {
        List<String> hobbies = Arrays.asList("Reading", "Gaming", "Coding");
        addRequest.setHobbies(hobbies);
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(testUserProfile);

        UserProfileResponseDTO result = userProfileRestService.createUserProfile(addRequest);

        assertNotNull(result);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }
}