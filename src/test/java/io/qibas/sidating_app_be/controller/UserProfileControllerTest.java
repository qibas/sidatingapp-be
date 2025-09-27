package io.qibas.sidating_app_be.controller;

import io.qibas.sidating_app_be.dto.user.CreateUserDto;
import io.qibas.sidating_app_be.dto.user.ReadUserProfileDto;
import io.qibas.sidating_app_be.dto.user.UpdateUserDto;
import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.service.UserProfileService;
import static org.mockito.ArgumentMatchers.any;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UserProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserProfileService userProfileService;

    private UUID existingId;
    private UUID fakeId = UUID.randomUUID();
    private ReadUserProfileDto dummyReadDto;
    private UserProfile dummyProfile;

    @BeforeEach
    void setUp() {
        existingId = UUID.randomUUID();
        
        dummyReadDto = ReadUserProfileDto.builder()
                .id(existingId)
                .name("Test User")
                .nickname("Tester")
                .email("test@example.com")
                .phoneNumber("0811223344")
                .birthdate(LocalDate.of(2000, 1, 1))
                .age(24)
                .ageGroup("18-25")
                .gender("MALE")
                .location("Jakarta")
                .bio("Test bio")
                .hobbies("Reading")
                .interests("Technology")
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        dummyProfile = UserProfile.builder()
                .id(existingId)
                .name("Test User")
                .nickname("Tester")
                .email("test@example.com")
                .phoneNumber("0811223344")
                .birthdate(LocalDate.of(2000, 1, 1))
                .gender("MALE")
                .location("Jakarta")
                .bio("Test bio")
                .hobbies("Reading")
                .interests("Technology")
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testGetAllProfilesWithoutSearch() throws Exception {
        // ✅ Setup mock sesuai dengan logic backend
        List<ReadUserProfileDto> profiles = Arrays.asList(dummyReadDto);
        when(userProfileService.getAllUserProfileDto()).thenReturn(profiles);

        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/view-all"))
                .andExpect(model().attributeExists("userProfiles"))
                .andExpect(model().attribute("searchQuery", ""));

        verify(userProfileService, times(1)).getAllUserProfileDto();
        verify(userProfileService, never()).searchUserProfilesByName(anyString());
    }

    @Test
    void testGetAllProfilesWithSearch() throws Exception {
        String searchQuery = "Test";
        List<ReadUserProfileDto> searchResults = Arrays.asList(dummyReadDto);
        when(userProfileService.searchUserProfilesByName(searchQuery)).thenReturn(searchResults);

        mockMvc.perform(get("/profile").param("search", searchQuery))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/view-all"))
                .andExpect(model().attributeExists("userProfiles"))
                .andExpect(model().attribute("searchQuery", searchQuery));

        verify(userProfileService, times(1)).searchUserProfilesByName(searchQuery);
        verify(userProfileService, never()).getAllUserProfileDto();
    }

    @Test
    void testGetAllProfilesWithEmptySearch() throws Exception {
        List<ReadUserProfileDto> profiles = Arrays.asList(dummyReadDto);
        when(userProfileService.getAllUserProfileDto()).thenReturn(profiles);

        mockMvc.perform(get("/profile").param("search", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/view-all"))
                .andExpect(model().attributeExists("userProfiles"))
                .andExpect(model().attribute("searchQuery", ""));

        verify(userProfileService, times(1)).getAllUserProfileDto();
        verify(userProfileService, never()).searchUserProfilesByName(anyString());
    }

    @Test
    void testSearchProfilesNoResults() throws Exception {
        String searchQuery = "NonExistent";
        when(userProfileService.searchUserProfilesByName(searchQuery)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/profile").param("search", searchQuery))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/view-all"))
                .andExpect(model().attribute("userProfiles", hasSize(0)))
                .andExpect(model().attribute("searchQuery", searchQuery));

        verify(userProfileService, times(1)).searchUserProfilesByName(searchQuery);
    }

    @Test
    void testGetProfileByIdFound() throws Exception {
        when(userProfileService.getUserProfileDto(existingId)).thenReturn(dummyReadDto);

        mockMvc.perform(get("/profile/" + existingId))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/detail"))
                .andExpect(model().attribute("userProfile", dummyReadDto));

        verify(userProfileService, times(1)).getUserProfileDto(existingId);
    }

    @Test
    void testGetProfileByIdNotFound() throws Exception {
        when(userProfileService.getUserProfileDto(fakeId)).thenReturn(null);

        mockMvc.perform(get("/profile/" + fakeId))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"))
                .andExpect(model().attribute("title", "Profile Not Found"))
                .andExpect(model().attribute("message", "Profile with ID = " + fakeId + " not found."));

        verify(userProfileService, times(1)).getUserProfileDto(fakeId);
    }

    @Test
    void testFormCreateProfile() throws Exception {
        mockMvc.perform(get("/profile/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/form"))
                .andExpect(model().attribute("isEdit", false))
                .andExpect(model().attributeExists("createUserDto"))
                .andExpect(model().attributeExists("updateUserDto"));
    }

    @Test
    void testCreateProfileSuccess() throws Exception {
        when(userProfileService.createUserProfile(any(CreateUserDto.class))).thenReturn(dummyProfile);

        mockMvc.perform(post("/profile/create")
                .param("name", "Test User")
                .param("nickname", "Tester")
                .param("email", "test@example.com")
                .param("phoneNumber", "0811223344")
                .param("birthdate", "2000-01-01")
                .param("gender", "MALE")
                .param("location", "Jakarta")
                .param("bio", "Test bio")
                .param("hobbies", "Reading")
                .param("interests", "Technology")
                .param("isActive", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        verify(userProfileService, times(1)).createUserProfile(any(CreateUserDto.class));
    }

    @Test
    void testFormEditProfileFound() throws Exception {
        when(userProfileService.getUserProfile(existingId)).thenReturn(dummyProfile);

        mockMvc.perform(get("/profile/update/" + existingId))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/form"))
                .andExpect(model().attribute("isEdit", true))
                .andExpect(model().attributeExists("updateUserDto"))
                .andExpect(model().attributeExists("createUserDto"))
                .andExpect(model().attribute("profileId", existingId));

        verify(userProfileService, times(1)).getUserProfile(existingId);
    }

    @Test
    void testFormEditProfileNotFound() throws Exception {
        when(userProfileService.getUserProfile(fakeId)).thenReturn(null);

        mockMvc.perform(get("/profile/update/" + fakeId))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"))
                .andExpect(model().attribute("title", "Profile Not Found"))
                .andExpect(model().attribute("message", "Profile with ID = " + fakeId + " not found."));

        verify(userProfileService, times(1)).getUserProfile(fakeId);
    }

    @Test
    void testUpdateProfileSuccess() throws Exception {
        when(userProfileService.updateUserProfile(any(UpdateUserDto.class))).thenReturn(dummyProfile);

        mockMvc.perform(post("/profile/update/" + existingId)
                .param("name", "Updated User")
                .param("nickname", "UpdatedNick")
                .param("email", "updated@example.com")
                .param("phoneNumber", "08111223344")
                .param("birthdate", "1999-12-31")
                .param("gender", "MALE")
                .param("location", "Bandung")
                .param("bio", "Updated bio")
                .param("hobbies", "Gaming")
                .param("interests", "Sports")
                .param("isActive", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        verify(userProfileService, times(1)).updateUserProfile(any(UpdateUserDto.class));
    }

    @Test
    void testUpdateProfileNotFound() throws Exception {
        when(userProfileService.updateUserProfile(any(UpdateUserDto.class))).thenReturn(null);

        mockMvc.perform(post("/profile/update/" + fakeId)
                .param("name", "Not Exist")
                .param("nickname", "None")
                .param("email", "none@example.com")
                .param("phoneNumber", "0800000000")
                .param("birthdate", "1990-01-01")
                .param("gender", "MALE")
                .param("location", "Jakarta")
                .param("bio", "None")
                .param("hobbies", "None")
                .param("interests", "None")
                .param("isActive", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        verify(userProfileService, times(1)).updateUserProfile(any(UpdateUserDto.class));
    }

    @Test
    void testDeleteProfileSuccess() throws Exception {
        when(userProfileService.deleteProfile(existingId)).thenReturn(dummyProfile);

        mockMvc.perform(post("/profile/delete/" + existingId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        verify(userProfileService, times(1)).deleteProfile(existingId);
    }

    @Test
    void testDeleteProfileNotFound() throws Exception {
        when(userProfileService.deleteProfile(fakeId)).thenReturn(null);

        mockMvc.perform(post("/profile/delete/" + fakeId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        verify(userProfileService, times(1)).deleteProfile(fakeId);
    }

    @Test
    void testMatchForm() throws Exception {
        List<UserProfile> profiles = Arrays.asList(dummyProfile);
        when(userProfileService.getAllUserProfile()).thenReturn(profiles);

        mockMvc.perform(get("/profile/match"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/match"))
                .andExpect(model().attributeExists("userProfiles"));

        verify(userProfileService, times(1)).getAllUserProfile();
    }

    @Test
    void testMatchScoreSuccess() throws Exception {
        UUID user1Id = UUID.randomUUID();
        UUID user2Id = UUID.randomUUID();
        
        UserProfile user1 = UserProfile.builder()
                .id(user1Id)
                .name("User1")
                .nickname("U1")
                .gender("MALE")
                .build();
        UserProfile user2 = UserProfile.builder()
                .id(user2Id)
                .name("User2")
                .nickname("U2")
                .gender("FEMALE")
                .build();

        List<UserProfile> profiles = Arrays.asList(user1, user2);
        
        when(userProfileService.getAllUserProfile()).thenReturn(profiles);
        when(userProfileService.getUserProfile(user1Id)).thenReturn(user1);
        when(userProfileService.getUserProfile(user2Id)).thenReturn(user2);
        when(userProfileService.generateMatchScore(user1Id, user2Id)).thenReturn(85);
        when(userProfileService.getMatchMessage(85)).thenReturn("Cocok");
        when(userProfileService.getMatchImage(85)).thenReturn("https://example.com/couple.jpg");

        mockMvc.perform(post("/profile/match")
                .param("user1Id", user1Id.toString())
                .param("user2Id", user2Id.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/match"))
                .andExpect(model().attributeExists("userProfiles"))
                .andExpect(model().attribute("user1", user1))
                .andExpect(model().attribute("user2", user2))
                .andExpect(model().attribute("score", 85))
                .andExpect(model().attribute("message", "Cocok"))
                .andExpect(model().attribute("imageUrl", "https://example.com/couple.jpg"))
                .andExpect(model().attribute("user1Id", user1Id))
                .andExpect(model().attribute("user2Id", user2Id));

        verify(userProfileService, times(1)).getAllUserProfile();
        verify(userProfileService, times(1)).generateMatchScore(user1Id, user2Id);
        verify(userProfileService, times(1)).getUserProfile(user1Id);
        verify(userProfileService, times(1)).getUserProfile(user2Id);
        verify(userProfileService, times(1)).getMatchMessage(85);
        verify(userProfileService, times(1)).getMatchImage(85);
    }

    @Test
    void testMatchScoreSameUser() throws Exception {
        UUID userId = UUID.randomUUID();
        List<UserProfile> profiles = Arrays.asList(dummyProfile);
        when(userProfileService.getAllUserProfile()).thenReturn(profiles);

        mockMvc.perform(post("/profile/match")
                .param("user1Id", userId.toString())
                .param("user2Id", userId.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/match"))
                .andExpect(model().attributeExists("userProfiles"))
                .andExpect(model().attribute("errorMessage", "Please select two different users for matching."));

        verify(userProfileService, times(1)).getAllUserProfile();
        verify(userProfileService, never()).generateMatchScore(any(), any());
    }

    @Test
    void testMatchScoreUserNotFound() throws Exception {
        UUID user1Id = UUID.randomUUID();
        UUID user2Id = UUID.randomUUID();
        List<UserProfile> profiles = Arrays.asList(dummyProfile);

        when(userProfileService.getAllUserProfile()).thenReturn(profiles);
        when(userProfileService.generateMatchScore(user1Id, user2Id)).thenReturn(0); // Return 0 for not found

        mockMvc.perform(post("/profile/match")
                .param("user1Id", user1Id.toString())
                .param("user2Id", user2Id.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/match"))
                .andExpect(model().attributeExists("userProfiles"))
                .andExpect(model().attribute("errorMessage", "One or both users not found."));

        verify(userProfileService, times(1)).getAllUserProfile();
        verify(userProfileService, times(1)).generateMatchScore(user1Id, user2Id);
    }

    @Test
    void testFormMatchScore() throws Exception {
        mockMvc.perform(get("/profile/match"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/match"))
                .andExpect(model().attributeExists("userProfiles"));
    }

    @Test
    void testCalculateMatchScore_SameGender() throws Exception {
        UserProfile user1 = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("User1")
                .nickname("U1")
                .gender("MALE")
                .build();
        UserProfile user2 = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("User2")
                .nickname("U2")
                .gender("MALE")
                .build();

        when(userProfileService.getUserProfile(user1.getId())).thenReturn(user1);
        when(userProfileService.getUserProfile(user2.getId())).thenReturn(user2);
        when(userProfileService.getAllUserProfile()).thenReturn(List.of(user1, user2));

        mockMvc.perform(post("/profile/match")
                .param("user1Id", user1.getId().toString())
                .param("user2Id", user2.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/match"))
                .andExpect(model().attributeExists("matchScore"))
                .andExpect(model().attributeExists("message"))
                .andExpect(model().attributeExists("imageUrl"))
                .andExpect(model().attribute("message", is("Sebatas Teman")))
                .andExpect(model().attribute("imageUrl", containsString("idntimes.com")));
    }

    @Test
    void testCalculateMatchScore_DifferentGender() throws Exception {
        UserProfile user1 = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("User1")
                .nickname("U1")
                .gender("MALE")
                .build();
        UserProfile user2 = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("User2")
                .nickname("U2")
                .gender("FEMALE")
                .build();

        when(userProfileService.getUserProfile(user1.getId())).thenReturn(user1);
        when(userProfileService.getUserProfile(user2.getId())).thenReturn(user2);
        when(userProfileService.getAllUserProfile()).thenReturn(List.of(user1, user2));

        mockMvc.perform(post("/profile/match")
                .param("user1Id", user1.getId().toString())
                .param("user2Id", user2.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/match"))
                .andExpect(model().attributeExists("matchScore"))
                .andExpect(model().attributeExists("message"))
                .andExpect(model().attributeExists("imageUrl"));
                // Untuk pesan dan gambar, bisa dicek sesuai logic score jika ingin lebih spesifik
    }
}