package io.qibas.sidating_app_be.controller;

import io.qibas.sidating_app_be.dto.user.CreateUserDto;
import io.qibas.sidating_app_be.dto.user.ReadUserProfileDto;
import io.qibas.sidating_app_be.dto.user.UpdateUserDto;
import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.service.UserProfileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class UserProfileControllerTest {

    @Mock
    private UserProfileService userProfileService;

    @Mock
    private Model model;

    @Mock
    private BindingResult bindingResult;

    @Mock
    private RedirectAttributes redirectAttributes;

    @InjectMocks
    private UserProfileController userProfileController;

    private MockMvc mockMvc;

    private UUID testId;
    private UserProfile testUserProfile;
    private ReadUserProfileDto testReadDto;
    private CreateUserDto testCreateDto;
    private UpdateUserDto testUpdateDto;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userProfileController).build();
        testId = UUID.randomUUID();

        testUserProfile = new UserProfile();
        testUserProfile.setId(testId);
        testUserProfile.setName("John Doe");
        testUserProfile.setNickname("Johnny");
        testUserProfile.setEmail("john@example.com");
        testUserProfile.setPhoneNumber("081234567890");
        testUserProfile.setBirthdate(LocalDate.of(1990, 1, 1));
        testUserProfile.setGender("Male");
        testUserProfile.setLocation("Jakarta");
        testUserProfile.setBio("Test bio");
        testUserProfile.setHobbies("Reading");
        testUserProfile.setInterests("Technology");
        testUserProfile.setActive(true);

        testReadDto = new ReadUserProfileDto();
        testReadDto.setId(testId);
        testReadDto.setName("John Doe");

        testCreateDto = new CreateUserDto();
        testCreateDto.setName("John Doe");
        testCreateDto.setEmail("john@example.com");

        testUpdateDto = UpdateUserDto.builder()
                .id(testId)
                .name("John Doe Updated")
                .email("john.updated@example.com")
                .build();
    }

    @Test
    void getAllProfile_WithoutSearch_ReturnsAllProfiles() throws Exception {
        List<ReadUserProfileDto> profiles = Arrays.asList(testReadDto);
        when(userProfileService.getAllUserProfileDto()).thenReturn(profiles);

        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/view-all"))
                .andExpect(model().attributeExists("userProfiles"))
                .andExpect(model().attribute("searchQuery", ""));

        verify(userProfileService).getAllUserProfileDto();
        verify(userProfileService, never()).searchUserProfilesByName(anyString());
    }

    @Test
    void getAllProfile_WithSearch_ReturnsFilteredProfiles() throws Exception {
        List<ReadUserProfileDto> profiles = Arrays.asList(testReadDto);
        when(userProfileService.searchUserProfilesByName("John")).thenReturn(profiles);

        mockMvc.perform(get("/profile").param("search", "John"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/view-all"))
                .andExpect(model().attributeExists("userProfiles"))
                .andExpect(model().attribute("searchQuery", "John"));

        verify(userProfileService).searchUserProfilesByName("John");
    }

    @Test
    void getAllProfile_WithSearchNoResults_ShowsMessage() throws Exception {
        when(userProfileService.searchUserProfilesByName("NonExistent")).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/profile").param("search", "NonExistent"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/view-all"))
                .andExpect(model().attribute("searchMessage", "No profiles found for 'NonExistent'"));

        verify(userProfileService).searchUserProfilesByName("NonExistent");
    }

    @Test
    void getAllProfile_WithSearchEmptyString_ReturnsAllProfiles() throws Exception {
        List<ReadUserProfileDto> profiles = Arrays.asList(testReadDto);
        when(userProfileService.getAllUserProfileDto()).thenReturn(profiles);

        mockMvc.perform(get("/profile").param("search", "   "))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/view-all"));

        verify(userProfileService).getAllUserProfileDto();
    }

    @Test
    void getProfileById_Success_ReturnsDetailView() throws Exception {
        when(userProfileService.getUserProfileDto(testId)).thenReturn(testReadDto);

        mockMvc.perform(get("/profile/{id}", testId))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/detail"))
                .andExpect(model().attributeExists("userProfile"));

        verify(userProfileService).getUserProfileDto(testId);
    }

    @Test
    void getProfileById_NotFound_Returns404() throws Exception {
        when(userProfileService.getUserProfileDto(testId)).thenReturn(null);

        mockMvc.perform(get("/profile/{id}", testId))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"))
                .andExpect(model().attribute("title", "Profile Not Found"));

        verify(userProfileService).getUserProfileDto(testId);
    }

    @Test
    void formProfile_ReturnsFormView() throws Exception {
        mockMvc.perform(get("/profile/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/form"))
                .andExpect(model().attributeExists("createUserDto"))
                .andExpect(model().attributeExists("updateUserDto"))
                .andExpect(model().attribute("isEdit", false));
    }

    @Test
    void createProfile_Success_RedirectsToProfileList() throws Exception {
        when(bindingResult.hasErrors()).thenReturn(false);
        when(userProfileService.createUserProfile(any(CreateUserDto.class))).thenReturn(testUserProfile);

        String viewName = userProfileController.createProfile(testCreateDto, bindingResult, model, redirectAttributes);

        assertEquals("redirect:/profile", viewName);
        verify(userProfileService).createUserProfile(any(CreateUserDto.class));
        verify(redirectAttributes).addFlashAttribute(eq("successMessage"), anyString());
    }

    @Test
    void createProfile_ValidationError_ReturnsFormView() throws Exception {
        when(bindingResult.hasErrors()).thenReturn(true);
        List<FieldError> errors = Arrays.asList(new FieldError("createUserDto", "name", "Name is required"));
        when(bindingResult.getFieldErrors()).thenReturn(errors);

        String viewName = userProfileController.createProfile(testCreateDto, bindingResult, model, redirectAttributes);

        assertEquals("profile/form", viewName);
        verify(userProfileService, never()).createUserProfile(any(CreateUserDto.class));
        verify(model).addAttribute("isEdit", false);
    }

    @Test
    void createProfile_ServiceException_ReturnsFormWithError() throws Exception {
        when(bindingResult.hasErrors()).thenReturn(false);
        when(userProfileService.createUserProfile(any(CreateUserDto.class)))
                .thenThrow(new RuntimeException("Database error"));

        String viewName = userProfileController.createProfile(testCreateDto, bindingResult, model, redirectAttributes);

        assertEquals("profile/form", viewName);
        verify(model).addAttribute(eq("errorMessage"), anyString());
    }

    @Test
    void formEditProfile_Success_ReturnsFormView() throws Exception {
        when(userProfileService.getUserProfile(testId)).thenReturn(testUserProfile);

        mockMvc.perform(get("/profile/update/{id}", testId))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/form"))
                .andExpect(model().attributeExists("updateUserDto"))
                .andExpect(model().attributeExists("createUserDto"))
                .andExpect(model().attribute("isEdit", true))
                .andExpect(model().attribute("profileId", testId));

        verify(userProfileService).getUserProfile(testId);
    }

    @Test
    void formEditProfile_NotFound_Returns404() throws Exception {
        when(userProfileService.getUserProfile(testId)).thenReturn(null);

        mockMvc.perform(get("/profile/update/{id}", testId))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"));

        verify(userProfileService).getUserProfile(testId);
    }

    @Test
    void updateProfile_Success_RedirectsToProfileList() throws Exception {
        when(bindingResult.hasErrors()).thenReturn(false);
        when(userProfileService.updateUserProfile(any(UpdateUserDto.class))).thenReturn(testUserProfile);

        String viewName = userProfileController.updateProfile(testId, testUpdateDto, bindingResult, model, redirectAttributes);

        assertEquals("redirect:/profile", viewName);
        verify(userProfileService).updateUserProfile(any(UpdateUserDto.class));
        verify(redirectAttributes).addFlashAttribute(eq("successMessage"), anyString());
    }

    @Test
    void updateProfile_ValidationError_ReturnsFormView() throws Exception {
        when(bindingResult.hasErrors()).thenReturn(true);

        String viewName = userProfileController.updateProfile(testId, testUpdateDto, bindingResult, model, redirectAttributes);

        assertEquals("profile/form", viewName);
        verify(model).addAttribute("isEdit", true);
        verify(model).addAttribute("profileId", testId);
    }

    @Test
    void updateProfile_NotFound_RedirectsWithError() throws Exception {
        when(bindingResult.hasErrors()).thenReturn(false);
        when(userProfileService.updateUserProfile(any(UpdateUserDto.class))).thenReturn(null);

        String viewName = userProfileController.updateProfile(testId, testUpdateDto, bindingResult, model, redirectAttributes);

        assertEquals("redirect:/profile", viewName);
        verify(redirectAttributes).addFlashAttribute(eq("errorMessage"), anyString());
    }

    @Test
    void updateProfile_ServiceException_ReturnsFormWithError() throws Exception {
        when(bindingResult.hasErrors()).thenReturn(false);
        when(userProfileService.updateUserProfile(any(UpdateUserDto.class)))
                .thenThrow(new RuntimeException("Update failed"));

        String viewName = userProfileController.updateProfile(testId, testUpdateDto, bindingResult, model, redirectAttributes);

        assertEquals("profile/form", viewName);
        verify(model).addAttribute(eq("errorMessage"), anyString());
    }

    @Test
    void deleteProfile_Success_RedirectsWithSuccess() throws Exception {
        when(userProfileService.deleteProfile(testId)).thenReturn(testUserProfile);

        mockMvc.perform(post("/profile/delete/{id}", testId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        verify(userProfileService).deleteProfile(testId);
    }

    @Test
    void deleteProfile_NotFound_RedirectsWithError() throws Exception {
        when(userProfileService.deleteProfile(testId)).thenReturn(null);

        String viewName = userProfileController.deleteProfile(testId, redirectAttributes);

        assertEquals("redirect:/profile", viewName);
        verify(redirectAttributes).addFlashAttribute(eq("errorMessage"), anyString());
    }

    @Test
    void matchForm_ReturnsMatchView() throws Exception {
        List<UserProfile> profiles = Arrays.asList(testUserProfile);
        when(userProfileService.getAllUserProfile()).thenReturn(profiles);

        mockMvc.perform(get("/profile/match"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/match"))
                .andExpect(model().attributeExists("userProfiles"));

        verify(userProfileService).getAllUserProfile();
    }

    @Test
    void matchScore_Success_ReturnsMatchResult() throws Exception {
        UUID user2Id = UUID.randomUUID();
        UserProfile user2 = new UserProfile();
        user2.setId(user2Id);
        user2.setName("Jane Doe");

        List<UserProfile> profiles = Arrays.asList(testUserProfile, user2);
        when(userProfileService.getAllUserProfile()).thenReturn(profiles);
        when(userProfileService.getRandomMatchScore(testId, user2Id)).thenReturn(85);
        when(userProfileService.getUserProfile(testId)).thenReturn(testUserProfile);
        when(userProfileService.getUserProfile(user2Id)).thenReturn(user2);
        when(userProfileService.getMatchMessage(85)).thenReturn("Great match!");
        when(userProfileService.getMatchImage(85)).thenReturn("match-high.png");

        mockMvc.perform(post("/profile/match")
                        .param("user1Id", testId.toString())
                        .param("user2Id", user2Id.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/match"))
                .andExpect(model().attributeExists("user1"))
                .andExpect(model().attributeExists("user2"))
                .andExpect(model().attribute("score", 85))
                .andExpect(model().attributeExists("message"))
                .andExpect(model().attributeExists("imageUrl"));

        verify(userProfileService).getRandomMatchScore(testId, user2Id);
    }

    @Test
    void matchScore_SameUsers_ReturnsError() throws Exception {
        List<UserProfile> profiles = Arrays.asList(testUserProfile);
        when(userProfileService.getAllUserProfile()).thenReturn(profiles);

        String viewName = userProfileController.matchScore(testId, testId, model);

        assertEquals("profile/match", viewName);
        verify(model).addAttribute(eq("errorMessage"), eq("Please select two different users for matching."));
        verify(userProfileService, never()).getRandomMatchScore(any(), any());
    }

    @Test
    void matchScore_ScoreNull_ReturnsError() throws Exception {
        UUID user2Id = UUID.randomUUID();
        List<UserProfile> profiles = Arrays.asList(testUserProfile);
        when(userProfileService.getAllUserProfile()).thenReturn(profiles);
        when(userProfileService.getRandomMatchScore(testId, user2Id)).thenReturn(null);

        String viewName = userProfileController.matchScore(testId, user2Id, model);

        assertEquals("profile/match", viewName);
        verify(model).addAttribute(eq("errorMessage"), eq("One or both users not found."));
    }

    @Test
    void matchScore_ScoreZero_ReturnsError() throws Exception {
        UUID user2Id = UUID.randomUUID();
        List<UserProfile> profiles = Arrays.asList(testUserProfile);
        when(userProfileService.getAllUserProfile()).thenReturn(profiles);
        when(userProfileService.getRandomMatchScore(testId, user2Id)).thenReturn(0);

        String viewName = userProfileController.matchScore(testId, user2Id, model);

        assertEquals("profile/match", viewName);
        verify(model).addAttribute(eq("errorMessage"), eq("One or both users not found."));
    }

    @Test
    void getAllProfile_WithEmptyPath_ReturnsAllProfiles() throws Exception {
        List<ReadUserProfileDto> profiles = Arrays.asList(testReadDto);
        when(userProfileService.getAllUserProfileDto()).thenReturn(profiles);

        mockMvc.perform(get("/profile/"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile/view-all"));

        verify(userProfileService).getAllUserProfileDto();
    }
}