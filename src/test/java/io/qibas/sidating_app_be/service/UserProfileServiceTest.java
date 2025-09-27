package io.qibas.sidating_app_be.service;

import io.qibas.sidating_app_be.dto.user.CreateUserDto;
import io.qibas.sidating_app_be.dto.user.ReadUserProfileDto;
import io.qibas.sidating_app_be.dto.user.UpdateUserDto;
import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.repository.UserProfileRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@SpringBootTest
@AutoConfigureMockMvc
class UserProfileServiceTest {

    @MockBean
    private UserProfileRepository userProfileRepository;

    @Autowired
    private UserProfileService userProfileService;

    private UserProfile user1, user2, user3;
    private UUID user1ID, user2ID, user3ID;
    private CreateUserDto createUserDto;
    private UpdateUserDto updateUserDto;

    @BeforeEach
    void setUp() {
        user1ID = UUID.randomUUID();
        user2ID = UUID.randomUUID();
        user3ID = UUID.randomUUID();
        
        user1 = UserProfile.builder()
                .id(user1ID)
                .name("John Doe")
                .nickname("Johnny")
                .email("john@example.com")
                .phoneNumber("0811223344")
                .birthdate(LocalDate.of(2000, 1, 1))
                .gender("MALE")
                .location("Jakarta")
                .bio("Software Engineer")
                .hobbies("Reading, Gaming")
                .interests("Technology, Sports")
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        user2 = UserProfile.builder()
                .id(user2ID)
                .name("Jane Smith")
                .nickname("Janie")
                .email("jane@example.com")
                .phoneNumber("0812334455")
                .birthdate(LocalDate.of(2001, 2, 2))
                .gender("FEMALE")
                .location("Bandung")
                .bio("Designer")
                .hobbies("Drawing, Music")
                .interests("Art, Travel")
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        user3 = UserProfile.builder()
                .id(user3ID)
                .name("Bob Wilson")
                .nickname("Bobby")
                .email("bob@example.com")
                .phoneNumber("0813445566")
                .birthdate(LocalDate.of(1999, 3, 3))
                .gender("MALE")
                .location("Surabaya")
                .bio("Student")
                .hobbies("Sports, Cooking")
                .interests("Fitness, Food")
                .isActive(false) // Inactive user
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        createUserDto = CreateUserDto.builder()
                .name("Test User")
                .nickname("Tester")
                .email("test@example.com")
                .phoneNumber("0814556677")
                .birthdate(LocalDate.of(2002, 4, 4))
                .gender("MALE")
                .location("Yogyakarta")
                .bio("Test Bio")
                .hobbies("Testing")
                .interests("Quality Assurance")
                .isActive(true)
                .build();

        updateUserDto = UpdateUserDto.builder()
                .id(user1ID)
                .name("John Doe Updated")
                .nickname("Johnny Updated")
                .email("john.updated@example.com")
                .phoneNumber("0815667788")
                .birthdate(LocalDate.of(2000, 1, 1))
                .gender("MALE")
                .location("Jakarta Updated")
                .bio("Senior Software Engineer")
                .hobbies("Reading, Gaming, Coding")
                .interests("Technology, Sports, AI")
                .isActive(true)
                .build();
    }

    @Test
    void testCreateUserProfile() {
        UserProfile expectedUser = UserProfile.builder()
                .id(UUID.randomUUID())
                .name(createUserDto.getName())
                .nickname(createUserDto.getNickname())
                .email(createUserDto.getEmail())
                .phoneNumber(createUserDto.getPhoneNumber())
                .birthdate(createUserDto.getBirthdate())
                .gender(createUserDto.getGender())
                .location(createUserDto.getLocation())
                .bio(createUserDto.getBio())
                .hobbies(createUserDto.getHobbies())
                .interests(createUserDto.getInterests())
                .isActive(createUserDto.getIsActive())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(expectedUser);

        UserProfile createdUser = userProfileService.createUserProfile(createUserDto);

        assertNotNull(createdUser);
        assertEquals(createUserDto.getName(), createdUser.getName());
        assertEquals(createUserDto.getNickname(), createdUser.getNickname());
        assertEquals(createUserDto.getEmail(), createdUser.getEmail());
        assertEquals(createUserDto.getGender(), createdUser.getGender());
        assertTrue(createdUser.isActive()); // ✅ Gunakan isActive() bukan getIsActive()

        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void testGetAllUserProfile() {
        // ✅ Sesuai dengan repository method yang ada
        List<UserProfile> activeUsers = Arrays.asList(user1, user2);
        when(userProfileRepository.findAllNotDeleted()).thenReturn(activeUsers);

        List<UserProfile> result = userProfileService.getAllUserProfile();

        assertNotNull(result);
        assertEquals(2, result.size());

        verify(userProfileRepository, times(1)).findAllNotDeleted();
    }

    @Test
    void testGetAllUserProfileDto() {
        List<UserProfile> activeUsers = Arrays.asList(user1, user2);
        when(userProfileRepository.findAllNotDeleted()).thenReturn(activeUsers);

        List<ReadUserProfileDto> result = userProfileService.getAllUserProfileDto();

        assertNotNull(result);
        assertEquals(2, result.size());
        
        ReadUserProfileDto dto1 = result.get(0);
        assertEquals(user1.getName(), dto1.getName());
        assertEquals(user1.getEmail(), dto1.getEmail());
        assertNotNull(dto1.getAge());
        assertNotNull(dto1.getAgeGroup());

        verify(userProfileRepository, times(1)).findAllNotDeleted();
    }

    @Test
    void testGetUserProfileById() {
        // ✅ Sesuai dengan service implementation yang menggunakan findByIdNotDeleted
        when(userProfileRepository.findByIdNotDeleted(user1ID)).thenReturn(Optional.of(user1));
        when(userProfileRepository.findByIdNotDeleted(user3ID)).thenReturn(Optional.empty());

        UserProfile foundUser = userProfileService.getUserProfile(user1ID);
        assertNotNull(foundUser);
        assertEquals(user1.getName(), foundUser.getName());

        UserProfile notFoundUser = userProfileService.getUserProfile(user3ID);
        assertNull(notFoundUser);

        verify(userProfileRepository, times(1)).findByIdNotDeleted(user1ID);
        verify(userProfileRepository, times(1)).findByIdNotDeleted(user3ID);
    }

    @Test
    void testGetUserProfileDto() {
        when(userProfileRepository.findByIdNotDeleted(user1ID)).thenReturn(Optional.of(user1));
        when(userProfileRepository.findByIdNotDeleted(user3ID)).thenReturn(Optional.empty());

        ReadUserProfileDto foundDto = userProfileService.getUserProfileDto(user1ID);
        assertNotNull(foundDto);
        assertEquals(user1.getName(), foundDto.getName());
        assertEquals(user1.getEmail(), foundDto.getEmail());
        assertNotNull(foundDto.getAge());

        ReadUserProfileDto notFoundDto = userProfileService.getUserProfileDto(user3ID);
        assertNull(notFoundDto);

        verify(userProfileRepository, times(1)).findByIdNotDeleted(user1ID);
        verify(userProfileRepository, times(1)).findByIdNotDeleted(user3ID);
    }

    @Test
    void testUpdateUserProfile() {
        // ✅ Mock findById untuk mencari user yang akan di-update
        when(userProfileRepository.findById(user1ID)).thenReturn(Optional.of(user1));
        
        // ✅ Mock save method untuk return updated user
        UserProfile updatedUserProfile = user1.toBuilder()
                .name(updateUserDto.getName())
                .nickname(updateUserDto.getNickname())
                .email(updateUserDto.getEmail())
                .phoneNumber(updateUserDto.getPhoneNumber())
                .location(updateUserDto.getLocation())
                .bio(updateUserDto.getBio())
                .hobbies(updateUserDto.getHobbies())
                .interests(updateUserDto.getInterests())
                .updatedAt(LocalDateTime.now())
                .build();
                
        when(userProfileRepository.save(any(UserProfile.class))).thenReturn(updatedUserProfile);

        // ✅ Execute
        UserProfile updatedUser = userProfileService.updateUserProfile(updateUserDto);

        // ✅ Verify
        assertNotNull(updatedUser);
        assertEquals(updateUserDto.getName(), updatedUser.getName());
        assertEquals(updateUserDto.getNickname(), updatedUser.getNickname());
        assertEquals(updateUserDto.getEmail(), updatedUser.getEmail());
        assertEquals(updateUserDto.getLocation(), updatedUser.getLocation());
        assertEquals(updateUserDto.getBio(), updatedUser.getBio());

        verify(userProfileRepository, times(1)).findById(user1ID);
        verify(userProfileRepository, times(1)).save(any(UserProfile.class));
    }

    @Test
    void testUpdateUserProfileNotFound() {
        // ✅ Mock findById untuk return empty Optional
        when(userProfileRepository.findById(user3ID)).thenReturn(Optional.empty());

        UpdateUserDto updateDto = UpdateUserDto.builder()
                .id(user3ID)
                .name("Non Existent")
                .nickname("None")
                .email("none@example.com")
                .phoneNumber("0800000000")
                .birthdate(LocalDate.of(1990, 1, 1))
                .gender("MALE")
                .location("Jakarta")
                .bio("None")
                .hobbies("None")
                .interests("None")
                .isActive(true)
                .build();

        // ✅ Execute
        UserProfile result = userProfileService.updateUserProfile(updateDto);

        // ✅ Verify
        assertNull(result);

        verify(userProfileRepository, times(1)).findById(user3ID);
        verify(userProfileRepository, never()).save(any(UserProfile.class));
    }

    @Test
    void testDeleteProfile() {
        // ✅ Mock findById untuk mencari user yang akan di-delete
        when(userProfileRepository.findById(user1ID)).thenReturn(Optional.of(user1));

        // ✅ Execute
        UserProfile deletedProfile = userProfileService.deleteProfile(user1ID);

        // ✅ Verify
        assertNotNull(deletedProfile);
        assertEquals(user1.getName(), deletedProfile.getName());
        assertEquals(user1.getId(), deletedProfile.getId());

        verify(userProfileRepository, times(1)).findById(user1ID);
        verify(userProfileRepository, times(1)).delete(user1);
    }

    @Test
    void testDeleteProfileNotFound() {
        // ✅ Mock findById untuk return empty Optional
        when(userProfileRepository.findById(user3ID)).thenReturn(Optional.empty());

        // ✅ Execute
        UserProfile result = userProfileService.deleteProfile(user3ID);

        // ✅ Verify
        assertNull(result);

        verify(userProfileRepository, times(1)).findById(user3ID);
        verify(userProfileRepository, never()).delete(any(UserProfile.class));
    }

    @Test
    void testDeleteProfileWithNullId() {
        // ✅ Execute dengan null ID
        UserProfile result = userProfileService.deleteProfile(null);

        // ✅ Verify
        assertNull(result);

        verify(userProfileRepository, never()).findById(any());
        verify(userProfileRepository, never()).delete(any(UserProfile.class));
    }

    @Test
    void testGenerateMatchScore() {
        when(userProfileRepository.findById(user1ID)).thenReturn(Optional.of(user1));
        when(userProfileRepository.findById(user2ID)).thenReturn(Optional.of(user2));

        Integer score = userProfileService.generateMatchScore(user1ID, user2ID);

        assertNotNull(score);
        assertTrue(score >= 50 && score <= 100, "Score should be between 50-100 for different genders");

        verify(userProfileRepository, times(1)).findById(user1ID);
        verify(userProfileRepository, times(1)).findById(user2ID);
    }

    @Test
    void testGenerateMatchScoreSameGender() {
        UserProfile anotherMale = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("Another Male")
                .gender("MALE")
                .birthdate(LocalDate.of(2000, 5, 5))
                .build();

        when(userProfileRepository.findById(user1ID)).thenReturn(Optional.of(user1));
        when(userProfileRepository.findById(anotherMale.getId())).thenReturn(Optional.of(anotherMale));

        Integer score = userProfileService.generateMatchScore(user1ID, anotherMale.getId());

        assertNotNull(score);
        assertTrue(score >= 0 && score <= 50, "Score should be between 0-50 for same genders");
    }

    @Test
    void testGenerateMatchScoreInvalidInputs() {
        assertEquals(0, userProfileService.generateMatchScore(null, user2ID));
        assertEquals(0, userProfileService.generateMatchScore(user1ID, null));
        assertEquals(0, userProfileService.generateMatchScore(null, null));
        assertEquals(0, userProfileService.generateMatchScore(user1ID, user1ID));

        UUID fakeId = UUID.randomUUID();
        when(userProfileRepository.findById(fakeId)).thenReturn(Optional.empty());
        assertEquals(0, userProfileService.generateMatchScore(user1ID, fakeId));
        assertEquals(0, userProfileService.generateMatchScore(fakeId, user2ID));
    }

    @Test
    void testGetMatchMessage() {
        // ✅ Sesuai dengan implementation yang sebenarnya di UserProfileServiceImpl
        assertEquals("Sebatas Teman", userProfileService.getMatchMessage(20));
        assertEquals("Sebatas Teman", userProfileService.getMatchMessage(40));
        assertEquals("Teman Sejati", userProfileService.getMatchMessage(60));
        assertEquals("Cocok", userProfileService.getMatchMessage(80));
        assertEquals("Cinta Abadi", userProfileService.getMatchMessage(95));

        assertEquals("Sebatas Teman", userProfileService.getMatchMessage(0));
        assertEquals("Cinta Abadi", userProfileService.getMatchMessage(100));
    }

    @Test
    void testGetMatchImage() {
        String lowScoreImage = userProfileService.getMatchImage(20);
        String highScoreImage = userProfileService.getMatchImage(90);
        
        assertNotNull(lowScoreImage);
        assertNotNull(highScoreImage);
        assertTrue(lowScoreImage.contains("http"));
        assertTrue(highScoreImage.contains("http"));
    }

    @Test
    void testSearchUserProfilesByName() {
        // ✅ Sesuai dengan method yang ada di repository
        List<UserProfile> searchResults = Arrays.asList(user1);
        when(userProfileRepository.findByNameContainingIgnoreCaseAndDeletedAtIsNullOrNicknameContainingIgnoreCaseAndDeletedAtIsNull("John", "John"))
                .thenReturn(searchResults);

        List<ReadUserProfileDto> result = userProfileService.searchUserProfilesByName("John");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(user1.getName(), result.get(0).getName());

        verify(userProfileRepository, times(1))
                .findByNameContainingIgnoreCaseAndDeletedAtIsNullOrNicknameContainingIgnoreCaseAndDeletedAtIsNull("John", "John");
    }

    @Test
    void testSearchUserProfilesByNameNoResults() {
        when(userProfileRepository.findByNameContainingIgnoreCaseAndDeletedAtIsNullOrNicknameContainingIgnoreCaseAndDeletedAtIsNull("NonExistent", "NonExistent"))
                .thenReturn(Collections.emptyList());

        List<ReadUserProfileDto> result = userProfileService.searchUserProfilesByName("NonExistent");

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(userProfileRepository, times(1))
                .findByNameContainingIgnoreCaseAndDeletedAtIsNullOrNicknameContainingIgnoreCaseAndDeletedAtIsNull("NonExistent", "NonExistent");
    }

    @Test
    void testSearchUserProfilesByNameEmptyQuery() {
        // ✅ Test untuk empty search query
        List<UserProfile> allUsers = Arrays.asList(user1, user2);
        when(userProfileRepository.findAllNotDeleted()).thenReturn(allUsers);

        List<ReadUserProfileDto> result = userProfileService.searchUserProfilesByName("");

        assertNotNull(result);
        assertEquals(2, result.size());

        verify(userProfileRepository, times(1)).findAllNotDeleted();
        verify(userProfileRepository, never()).findByNameContainingIgnoreCaseAndDeletedAtIsNullOrNicknameContainingIgnoreCaseAndDeletedAtIsNull(anyString(), anyString());
    }

    @Test
    void testSearchUserProfilesByNameNullQuery() {
        // ✅ Test untuk null search query
        List<UserProfile> allUsers = Arrays.asList(user1, user2);
        when(userProfileRepository.findAllNotDeleted()).thenReturn(allUsers);

        List<ReadUserProfileDto> result = userProfileService.searchUserProfilesByName(null);

        assertNotNull(result);
        assertEquals(2, result.size());

        verify(userProfileRepository, times(1)).findAllNotDeleted();
        verify(userProfileRepository, never()).findByNameContainingIgnoreCaseAndDeletedAtIsNullOrNicknameContainingIgnoreCaseAndDeletedAtIsNull(anyString(), anyString());
    }
}