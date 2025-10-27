package io.qibas.sidating_app_be.restcontroller;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.qibas.sidating_app_be.restcontroller.UserProfileRestController;
import io.qibas.sidating_app_be.restdto.request.userprofile.AddUserProfileRequestDTO;
import io.qibas.sidating_app_be.restdto.request.userprofile.UpdateUserProfileRequestDTO;
import io.qibas.sidating_app_be.restdto.response.userprofile.UserProfileResponseDTO;
import io.qibas.sidating_app_be.restservice.UserProfileRestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class UserProfileRestControllerTest {

    @Mock
    private UserProfileRestService userProfileRestService;

    @InjectMocks
    private UserProfileRestController userProfileRestController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private UUID testId;
    private UserProfileResponseDTO testResponseDTO;
    private AddUserProfileRequestDTO testAddRequestDTO;
    private UpdateUserProfileRequestDTO testUpdateRequestDTO;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userProfileRestController).build();
        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();

        testId = UUID.randomUUID();

        testResponseDTO = new UserProfileResponseDTO();
        testResponseDTO.setId(testId);
        testResponseDTO.setName("John Doe");
        testResponseDTO.setNickname("Johnny");
        testResponseDTO.setEmail("john@example.com");
        testResponseDTO.setPhoneNumber("081234567890");
        testResponseDTO.setBirthdate(LocalDate.of(1990, 1, 1));
        testResponseDTO.setGender("Male");
        testResponseDTO.setLocation("Jakarta");
        testResponseDTO.setBio("Test bio");
        testResponseDTO.setHobbies("Reading");
        testResponseDTO.setInterests("Technology");
        

        testAddRequestDTO = new AddUserProfileRequestDTO();
        testAddRequestDTO.setName("John Doe");
        testAddRequestDTO.setNickname("Johnny");
        testAddRequestDTO.setEmail("john@example.com");
        testAddRequestDTO.setPhoneNumber("081234567890");
        testAddRequestDTO.setBirthdate(LocalDate.of(1990, 1, 1));
        testAddRequestDTO.setGender("Male");
        testAddRequestDTO.setLocation("Jakarta");
        testAddRequestDTO.setBio("Test bio");


        testUpdateRequestDTO = new UpdateUserProfileRequestDTO();
        testUpdateRequestDTO.setId(testId);
        testUpdateRequestDTO.setName("John Doe Updated");
        testUpdateRequestDTO.setNickname("Johnny Updated");
        testUpdateRequestDTO.setEmail("john.updated@example.com");
        testUpdateRequestDTO.setPhoneNumber("081234567891");
        testUpdateRequestDTO.setBirthdate(LocalDate.of(1990, 1, 1));
        testUpdateRequestDTO.setGender("Male");
        testUpdateRequestDTO.setLocation("Bandung");
        testUpdateRequestDTO.setBio("Updated bio");

    }

    @Test
    void getAllProfile_WithoutSearch_ReturnsAllProfiles() throws Exception {
        List<UserProfileResponseDTO> profiles = Arrays.asList(testResponseDTO);
        when(userProfileRestService.getAllUserProfile()).thenReturn(profiles);

        mockMvc.perform(get("/api/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Data User Profile Berhasil Ditemukan"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.timestamp").exists());

        verify(userProfileRestService).getAllUserProfile();
        verify(userProfileRestService, never()).searchUserProfileByName(anyString());
    }

    @Test
    void getAllProfile_WithSearch_ReturnsFilteredProfiles() throws Exception {
        List<UserProfileResponseDTO> profiles = Arrays.asList(testResponseDTO);
        when(userProfileRestService.searchUserProfileByName("John")).thenReturn(profiles);

        mockMvc.perform(get("/api/profile")
                        .param("search", "John"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Data User Profile Berhasil Ditemukan"))
                .andExpect(jsonPath("$.data", hasSize(1)));

        verify(userProfileRestService).searchUserProfileByName("John");
        verify(userProfileRestService, never()).getAllUserProfile();
    }

    @Test
    void getAllProfile_WithSearchNoResults_ReturnsEmptyList() throws Exception {
        when(userProfileRestService.searchUserProfileByName("NonExistent"))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/profile")
                        .param("search", "NonExistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data", hasSize(0)));

        verify(userProfileRestService).searchUserProfileByName("NonExistent");
    }

    @Test
    void getUserProfile_Success_ReturnsProfile() throws Exception {
        when(userProfileRestService.getUserProfile(testId)).thenReturn(testResponseDTO);

        mockMvc.perform(get("/api/profile/{id}", testId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Data User Profile Berhasil Ditemukan"))
                .andExpect(jsonPath("$.data.id").value(testId.toString()))
                .andExpect(jsonPath("$.data.name").value("John Doe"))
                .andExpect(jsonPath("$.timestamp").exists());

        verify(userProfileRestService).getUserProfile(testId);
    }

    @Test
    void getUserProfile_NotFound_Returns404() throws Exception {
        when(userProfileRestService.getUserProfile(testId)).thenReturn(null);

        mockMvc.perform(get("/api/profile/{id}", testId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("User Profile Tidak Ditemukan"))
                .andExpect(jsonPath("$.data").doesNotExist());

        verify(userProfileRestService).getUserProfile(testId);
    }

    @Test
    void createUserProfile_Success_ReturnsCreatedProfile() throws Exception {
        when(userProfileRestService.createUserProfile(any(AddUserProfileRequestDTO.class)))
                .thenReturn(testResponseDTO);

        mockMvc.perform(post("/api/profile/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testAddRequestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Data User Profile Berhasil Dibuat"))
                .andExpect(jsonPath("$.data.id").value(testId.toString()))
                .andExpect(jsonPath("$.timestamp").exists());

        verify(userProfileRestService).createUserProfile(any(AddUserProfileRequestDTO.class));
    }

    @Test
    void createUserProfile_ValidationError_ReturnsBadRequest() throws Exception {
        AddUserProfileRequestDTO invalidDto = new AddUserProfileRequestDTO();
        // Leaving required fields empty to trigger validation errors

        mockMvc.perform(post("/api/profile/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists());

        verify(userProfileRestService, never()).createUserProfile(any());
    }

    @Test
    void createUserProfile_ServiceFails_ReturnsInternalServerError() throws Exception {
        when(userProfileRestService.createUserProfile(any(AddUserProfileRequestDTO.class)))
                .thenReturn(null);

        mockMvc.perform(post("/api/profile/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testAddRequestDTO)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("User Profile Gagal Dibuat"));

        verify(userProfileRestService).createUserProfile(any(AddUserProfileRequestDTO.class));
    }

    @Test
    void updateUserProfile_Success_ReturnsUpdatedProfile() throws Exception {
        when(userProfileRestService.updateUserProfile(any(UpdateUserProfileRequestDTO.class)))
                .thenReturn(testResponseDTO);

        mockMvc.perform(put("/api/profile/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUpdateRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Data User Profile Berhasil Diupdate"))
                .andExpect(jsonPath("$.data.id").value(testId.toString()))
                .andExpect(jsonPath("$.timestamp").exists());

        verify(userProfileRestService).updateUserProfile(any(UpdateUserProfileRequestDTO.class));
    }

    @Test
    void updateUserProfile_ValidationError_ReturnsBadRequest() throws Exception {
        UpdateUserProfileRequestDTO invalidDto = new UpdateUserProfileRequestDTO();
        // Leaving required fields empty

        mockMvc.perform(put("/api/profile/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists());

        verify(userProfileRestService, never()).updateUserProfile(any());
    }

    @Test
    void updateUserProfile_NotFound_Returns404() throws Exception {
        when(userProfileRestService.updateUserProfile(any(UpdateUserProfileRequestDTO.class)))
                .thenReturn(null);

        mockMvc.perform(put("/api/profile/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUpdateRequestDTO)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("User Profile Tidak Ditemukan"));

        verify(userProfileRestService).updateUserProfile(any(UpdateUserProfileRequestDTO.class));
    }

    @Test
    void updateUserProfile_ServiceException_ReturnsInternalServerError() throws Exception {
        when(userProfileRestService.updateUserProfile(any(UpdateUserProfileRequestDTO.class)))
                .thenThrow(new RuntimeException("Database connection failed"));

        mockMvc.perform(put("/api/profile/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUpdateRequestDTO)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Terjadi kesalahan pada server")));

        verify(userProfileRestService).updateUserProfile(any(UpdateUserProfileRequestDTO.class));
    }

    @Test
    void deleteUserProfile_Success_ReturnsDeletedProfile() throws Exception {
        when(userProfileRestService.deleteUserProfile(testId)).thenReturn(testResponseDTO);

        mockMvc.perform(delete("/api/profile/delete/{id}", testId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Data User Profile Berhasil Dihapus"))
                .andExpect(jsonPath("$.data.id").value(testId.toString()))
                .andExpect(jsonPath("$.timestamp").exists());

        verify(userProfileRestService).deleteUserProfile(testId);
    }

    @Test
    void deleteUserProfile_NotFound_Returns404() throws Exception {
        when(userProfileRestService.deleteUserProfile(testId)).thenReturn(null);

        mockMvc.perform(delete("/api/profile/delete/{id}", testId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("User Profile Tidak Ditemukan"));

        verify(userProfileRestService).deleteUserProfile(testId);
    }

    @Test
    void deleteUserProfile_ServiceException_ReturnsInternalServerError() throws Exception {
        when(userProfileRestService.deleteUserProfile(testId))
                .thenThrow(new RuntimeException("Delete operation failed"));

        mockMvc.perform(delete("/api/profile/delete/{id}", testId))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Terjadi kesalahan pada server")));

        verify(userProfileRestService).deleteUserProfile(testId);
    }

    @Test
    void testCorsConfiguration() throws Exception {
        mockMvc.perform(options("/api/profile")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk());
    }

    @Test
    void testBaseUrlConstant() {
        org.junit.jupiter.api.Assertions.assertEquals("/profile", 
            UserProfileRestController.BASE_URL);
    }

    @Test
    void testViewUserProfileConstant() {
        org.junit.jupiter.api.Assertions.assertEquals("/profile/{id}", 
            UserProfileRestController.VIEW_USER_PROFILE);
    }

    @Test
    void testCreateUserProfileConstant() {
        org.junit.jupiter.api.Assertions.assertEquals("/profile/create", 
            UserProfileRestController.CREATE_USER_PROFILE);
    }

    @Test
    void testUpdateUserProfileConstant() {
        org.junit.jupiter.api.Assertions.assertEquals("/profile/update", 
            UserProfileRestController.UPDATE_USER_PROFILE);
    }

    @Test
    void testDeleteUserProfileConstant() {
        org.junit.jupiter.api.Assertions.assertEquals("/profile/delete/{id}", 
            UserProfileRestController.DELETE_USER_PROFILE);
    }
}