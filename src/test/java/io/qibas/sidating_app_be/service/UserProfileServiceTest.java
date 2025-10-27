package io.qibas.sidating_app_be.service;

import io.qibas.sidating_app_be.dto.user.CreateUserDto;
import io.qibas.sidating_app_be.dto.user.ReadUserProfileDto;
import io.qibas.sidating_app_be.dto.user.UpdateUserDto;

import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.repository.UserProfileRepository;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
class UserProfileServiceTest {

    @Mock
    private UserProfileRepository userProfileRepository;

    @InjectMocks
    private UserProfileServiceImpl userProfileService;

    private UserProfile userProfile;
    private CreateUserDto createUserDto;
    private UpdateUserDto updateUserDto;

    @BeforeEach
    void setUp() {
        userProfile = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("Test User")
                .nickname("testuser")
                .gender("MALE")
                .birthdate(LocalDate.of(1995, 5, 15))
                .email("test@example.com")
                .phoneNumber("1234567890")
                .hobbies("Reading, Gaming")
                .location("Jakarta")
                .bio("Test bio")
                .interests("Technology, Music")
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        createUserDto = CreateUserDto.builder()
                .name("Test User")
                .nickname("testuser")
                .gender("MALE")
                .birthdate(LocalDate.of(1995, 5, 15))
                .email("test@example.com")
                .phoneNumber("1234567890")
                .hobbies("Reading, Gaming")
                .location("Jakarta")
                .bio("Test bio")
                .interests("Technology, Music")
                .isActive(true)
                .build();

        updateUserDto = UpdateUserDto.builder()
                .id(userProfile.getId())
                .name("Updated User")
                .nickname("updateduser")
                .gender("MALE")
                .birthdate(LocalDate.of(1995, 5, 15))
                .email("updated@example.com")
                .phoneNumber("1234567890")
                .hobbies("Updated hobbies")
                .location("Updated location")
                .bio("Updated bio")
                .interests("Updated interests")
                .isActive(false)
                .build();
    }

    @Test
    void testCreateUserProfile() {
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(userProfile);

        UserProfile result = userProfileService.createUserProfile(createUserDto);

        assertNotNull(result);
        assertEquals("Test User", result.getName());
        assertEquals("testuser", result.getNickname());
        assertEquals("test@example.com", result.getEmail());
        assertTrue(result.isActive());
        verify(userProfileRepository).save(any(UserProfile.class));
    }

    @Test
    void testGetAllUserProfile() {
        List<UserProfile> profiles = List.of(userProfile);
        when(userProfileRepository.findAll()).thenReturn(profiles);

        List<UserProfile> result = userProfileService.getAllUserProfile();

        assertEquals(1, result.size());
        assertEquals(userProfile.getId(), result.get(0).getId());
    }

    @Test
    void testGetAllUserProfileDto() {
        List<UserProfile> profiles = List.of(userProfile);
        when(userProfileRepository.findAll()).thenReturn(profiles);

        List<ReadUserProfileDto> result = userProfileService.getAllUserProfileDto();

        assertEquals(1, result.size());
        ReadUserProfileDto dto = result.get(0);
        assertEquals(userProfile.getId(), dto.getId());
        assertEquals(userProfile.getName(), dto.getName());
        assertNotNull(dto.getAge());
        assertNotNull(dto.getAgeGroup());
    }

    @Test
    void testSearchUserProfilesByName() {
        List<UserProfile> profiles = List.of(userProfile);
        when(userProfileRepository.findByNameContainingIgnoreCaseAndIsActiveTrueAndDeletedAtIsNull("Test")).thenReturn(profiles);

        List<ReadUserProfileDto> result = userProfileService.searchUserProfilesByName("Test");

        assertEquals(1, result.size());
        assertEquals(userProfile.getId(), result.get(0).getId());
    }

    @Test
    void testSearchUserProfilesByNameEmpty() {
        List<UserProfile> profiles = List.of(userProfile);
        when(userProfileRepository.findAll()).thenReturn(profiles);

        List<ReadUserProfileDto> result = userProfileService.searchUserProfilesByName("");

        assertEquals(1, result.size());
    }

    @Test
    void testSearchUserProfilesByNameNull() {
        List<UserProfile> profiles = List.of(userProfile);
        when(userProfileRepository.findAll()).thenReturn(profiles);

        List<ReadUserProfileDto> result = userProfileService.searchUserProfilesByName(null);

        assertEquals(1, result.size());
    }

    @Test
    void testGetUserProfile() {
        when(userProfileRepository.findById(userProfile.getId())).thenReturn(Optional.of(userProfile));

        UserProfile result = userProfileService.getUserProfile(userProfile.getId());

        assertNotNull(result);
        assertEquals(userProfile.getId(), result.getId());
    }

    @Test
    void testGetUserProfileNotFound() {
        UUID fakeId = UUID.randomUUID();
        when(userProfileRepository.findById(fakeId)).thenReturn(Optional.empty());

        UserProfile result = userProfileService.getUserProfile(fakeId);

        assertNull(result);
    }

    @Test
    void testGetUserProfileDto() {
        when(userProfileRepository.findById(userProfile.getId())).thenReturn(Optional.of(userProfile));

        ReadUserProfileDto result = userProfileService.getUserProfileDto(userProfile.getId());

        assertNotNull(result);
        assertEquals(userProfile.getId(), result.getId());
        assertEquals(userProfile.getName(), result.getName());
        assertNotNull(result.getAge());
        assertNotNull(result.getAgeGroup());
    }

    @Test
    void testGetUserProfileDtoNotFound() {
        UUID fakeId = UUID.randomUUID();
        when(userProfileRepository.findById(fakeId)).thenReturn(Optional.empty());

        ReadUserProfileDto result = userProfileService.getUserProfileDto(fakeId);

        assertNull(result);
    }

    @Test
    void testUpdateUserProfile() {
        when(userProfileRepository.findById(userProfile.getId())).thenReturn(Optional.of(userProfile));
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(userProfile);

        UserProfile result = userProfileService.updateUserProfile(updateUserDto);

        assertNotNull(result);
        verify(userProfileRepository).save(any(UserProfile.class));
    }

    @Test
    void testUpdateUserProfileNotFound() {
        UUID fakeId = UUID.randomUUID();
        updateUserDto.setId(fakeId);
        when(userProfileRepository.findById(fakeId)).thenReturn(Optional.empty());

        UserProfile result = userProfileService.updateUserProfile(updateUserDto);

        assertNull(result);
        verify(userProfileRepository, never()).save(any(UserProfile.class));
    }

    @Test
    void testDeleteProfile() {
        when(userProfileRepository.findById(userProfile.getId())).thenReturn(Optional.of(userProfile));
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(userProfile);

        UserProfile result = userProfileService.deleteProfile(userProfile.getId());

        assertNotNull(result);
        verify(userProfileRepository).save(any(UserProfile.class));
    }

    @Test
    void testDeleteProfileNotFound() {
        UUID fakeId = UUID.randomUUID();
        when(userProfileRepository.findById(fakeId)).thenReturn(Optional.empty());

        UserProfile result = userProfileService.deleteProfile(fakeId);

        assertNull(result);
        verify(userProfileRepository, never()).save(any(UserProfile.class));
    }

    @Test
    void testGetRandomMatchScore() {
        UUID userId1 = UUID.randomUUID();
        UUID userId2 = UUID.randomUUID();
        
        UserProfile user1 = UserProfile.builder()
                .id(userId1)
                .gender("MALE")
                .build();
        
        UserProfile user2 = UserProfile.builder()
                .id(userId2)
                .gender("FEMALE")
                .build();

        when(userProfileRepository.findById(userId1)).thenReturn(Optional.of(user1));
        when(userProfileRepository.findById(userId2)).thenReturn(Optional.of(user2));

        int score = userProfileService.getRandomMatchScore(userId1, userId2);

        assertTrue(score >= 0 && score <= 100);
    }

    @Test
    void testGetRandomMatchScoreSameUser() {
        UUID userId = UUID.randomUUID();
        
        int score = userProfileService.getRandomMatchScore(userId, userId);

        assertEquals(0, score);
    }

    @Test
    void testGetRandomMatchScoreNullUser() {
        UUID userId = UUID.randomUUID();
        
        int score = userProfileService.getRandomMatchScore(null, userId);

        assertEquals(0, score);
    }

    @Test
    void testGetRandomMatchScoreUserNotFound() {
        UUID userId1 = UUID.randomUUID();
        UUID userId2 = UUID.randomUUID();
        
        when(userProfileRepository.findById(userId1)).thenReturn(Optional.empty());
        when(userProfileRepository.findById(userId2)).thenReturn(Optional.empty());

        int score = userProfileService.getRandomMatchScore(userId1, userId2);

        assertEquals(0, score);
    }

    @Test
    void testGetMatchMessage() {
        assertEquals("Sebatas Teman", userProfileService.getMatchMessage(30));
        assertEquals("Teman Sejati", userProfileService.getMatchMessage(60));
        assertEquals("Cocok", userProfileService.getMatchMessage(80));
        assertEquals("Cinta Abadi", userProfileService.getMatchMessage(95));
    }

    @Test
    void testGetMatchImage() {
        String lowScoreImage = userProfileService.getMatchImage(30);
        String highScoreImage = userProfileService.getMatchImage(95);
        
        assertNotNull(lowScoreImage);
        assertNotNull(highScoreImage);
        assertTrue(lowScoreImage.startsWith("https://"));
        assertTrue(highScoreImage.startsWith("https://"));
    }

    @Test
    void testConvertToReadUserProfileDto() {
        List<UserProfile> profiles = List.of(userProfile);
        when(userProfileRepository.findAll()).thenReturn(profiles);

        List<ReadUserProfileDto> result = userProfileService.getAllUserProfileDto();

        assertEquals(1, result.size());
        ReadUserProfileDto dto = result.get(0);
        assertEquals(userProfile.getId(), dto.getId());
        assertEquals(userProfile.getName(), dto.getName());
        assertNotNull(dto.getAge());
        assertNotNull(dto.getAgeGroup());
        assertEquals(userProfile.getEmail(), dto.getEmail());
        assertEquals(userProfile.getPhoneNumber(), dto.getPhoneNumber());
    }

    @Test
    void testConvertToReadUserProfileDtoWithNullBirthdate() {
        UserProfile profileWithNullBirthdate = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("Test User")
                .nickname("testuser")
                .birthdate(null)
                .email("test@example.com")
                .phoneNumber("1234567890")
                .isActive(true)
                .build();

        List<UserProfile> profiles = List.of(profileWithNullBirthdate);
        when(userProfileRepository.findAll()).thenReturn(profiles);

        List<ReadUserProfileDto> result = userProfileService.getAllUserProfileDto();

        assertEquals(1, result.size());
        ReadUserProfileDto dto = result.get(0);
        assertNull(dto.getAge());
        assertNull(dto.getAgeGroup());
    }
}