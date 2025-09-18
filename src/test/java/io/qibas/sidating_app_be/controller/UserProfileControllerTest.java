package io.qibas.sidating_app_be.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.service.UserProfileService;
import  java.util.List;
import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserProfileController.class)
class UserProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserProfileService userProfileService;

    private UUID existingId;
    private UUID fakeId = UUID.randomUUID();
    private UserProfile dummyProfile;

    @BeforeEach
    void setUp() {
        existingId = UUID.randomUUID();
        fakeId = UUID.randomUUID();
        dummyProfile = UserProfile.builder()
                .id(existingId)
                .name("Test User")
                .nickname("Tester")
                .email("test@example.com")
                .phoneNumber("0811223344")
                .birthdate(LocalDate.of(2000, 1, 1))
                .build();

        when(userProfileService.getAllUserProfile()).thenReturn(List.of(dummyProfile));
        when(userProfileService.getUserProfile(existingId)).thenReturn(dummyProfile);
        when(userProfileService.getUserProfile(fakeId)).thenReturn(null);
        when(userProfileService.createUserProfile(any(UserProfile.class))).thenReturn(dummyProfile);
        when(userProfileService.updateUserProfile(any(UserProfile.class))).thenAnswer(invocation -> {
            UserProfile arg = invocation.getArgument(0);
            if (arg.getId() != null && arg.getId().equals(existingId)) return dummyProfile;
            return null;
        });
        when(userProfileService.deleteProfile(existingId)).thenReturn(dummyProfile);
        when(userProfileService.deleteProfile(fakeId)).thenReturn(null);
    }

    @Test
    void testGetAllProfiles() throws Exception {
        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/view-all"))
                .andExpect(model().attributeExists("userProfiles"));
    }

    @Test
    void testGetProfileByIdFound() throws Exception {
        mockMvc.perform(get("/profile/" + existingId))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/detail"))
                .andExpect(model().attributeExists("userProfile"));
    }

    @Test
    void testGetProfileByIdNotFound() throws Exception {
        mockMvc.perform(get("/profile/" + fakeId))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"))
                .andExpect(model().attributeExists("title"))
                .andExpect(model().attributeExists("message"));
    }

    @Test
    void testFormCreateProfile() throws Exception {
        mockMvc.perform(get("/profile/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/form"))
                .andExpect(model().attribute("isEdit", false))
                .andExpect(model().attributeExists("userProfile"));
    }

    @Test
    void testCreateProfile() throws Exception {
        mockMvc.perform(post("/profile/create")
                .param("name", "Test User")
                .param("nickname", "Tester")
                .param("email", "test@example.com")
                .param("phoneNumber", "0811223344")
                .param("birthdate", "2000-01-01"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));
    }

    @Test
    void testFormEditProfileFound() throws Exception {
        mockMvc.perform(get("/profile/update/" + existingId))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/form"))
                .andExpect(model().attribute("isEdit", true))
                .andExpect(model().attributeExists("userProfile"))
                .andExpect(model().attribute("profileId", existingId));
    }

    @Test
    void testFormEditProfileNotFound() throws Exception {
        mockMvc.perform(get("/profile/update/" + fakeId))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"))
                .andExpect(model().attributeExists("title"))
                .andExpect(model().attributeExists("message"));
    }

    @Test
    void testUpdateProfileFound() throws Exception {
        mockMvc.perform(post("/profile/update/" + existingId)
                .param("name", "Updated User")
                .param("nickname", "UpdatedNick")
                .param("email", "updated@example.com")
                .param("phoneNumber", "08111223344")
                .param("birthdate", "1999-12-31"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));
    }

    @Test
    void testUpdateProfileNotFound() throws Exception {
        mockMvc.perform(post("/profile/update/" + fakeId)
                .param("name", "Not Exist")
                .param("nickname", "None")
                .param("email", "none@example.com")
                .param("phoneNumber", "0800000")
                .param("birthdate", "1990-01-01"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));
    }

    @Test
    void testDeleteProfileFound() throws Exception {
        mockMvc.perform(delete("/profile/delete/" + existingId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));
    }

    @Test
    void testDeleteProfileNotFound() throws Exception {
        mockMvc.perform(delete("/profile/delete/" + fakeId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));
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