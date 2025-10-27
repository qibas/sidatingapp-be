package io.qibas.sidating_app_be.dto;

import io.qibas.sidating_app_be.dto.post.CreatePostDto;
import io.qibas.sidating_app_be.dto.post.ReadPostDto;
import io.qibas.sidating_app_be.dto.post.UpdatePostDto;
import io.qibas.sidating_app_be.dto.user.CreateUserDto;
import io.qibas.sidating_app_be.dto.user.ReadUserProfileDto;
import io.qibas.sidating_app_be.dto.user.UpdateUserDto;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DtoTest {

    @Test
    void testCreatePostDto() {
        UUID userProfileId = UUID.randomUUID();
        
        CreatePostDto dto = CreatePostDto.builder()
                .userProfileId(userProfileId)
                .imageUrl("https://example.com/image.jpg")
                .caption("Test Caption")
                .build();

        assertNotNull(dto);
        assertEquals(userProfileId, dto.getUserProfileId());
        assertEquals("https://example.com/image.jpg", dto.getImageUrl());
        assertEquals("Test Caption", dto.getCaption());

        // Test equals and hashCode
        CreatePostDto dto2 = CreatePostDto.builder()
                .userProfileId(userProfileId)
                .imageUrl("https://example.com/image.jpg")
                .caption("Test Caption")
                .build();

        assertEquals(dto, dto2);
        assertEquals(dto.hashCode(), dto2.hashCode());

        // Test toString
        String dtoString = dto.toString();
        assertNotNull(dtoString);
        assertTrue(dtoString.contains("CreatePostDto"));
    }

    @Test
    void testReadPostDto() {
        UUID postId = UUID.randomUUID();
        UUID userProfileId = UUID.randomUUID();
        List<String> likes = Arrays.asList("user1", "user2");
        LocalDateTime createdAt = LocalDateTime.now();

        ReadPostDto dto = ReadPostDto.builder()
                .id(postId)
                .userProfileId(userProfileId)
                .userProfileName("Test User")
                .imageUrl("https://example.com/image.jpg")
                .caption("Test Caption")
                .createdAt(createdAt)
                .likes(likes)
                .likeCount(2)
                .timeAgo("2 minutes ago")
                .build();

        assertNotNull(dto);
        assertEquals(postId, dto.getId());
        assertEquals(userProfileId, dto.getUserProfileId());
        assertEquals("Test User", dto.getUserProfileName());
        assertEquals("https://example.com/image.jpg", dto.getImageUrl());
        assertEquals("Test Caption", dto.getCaption());
        assertEquals(createdAt, dto.getCreatedAt());
        assertEquals(likes, dto.getLikes());
        assertEquals(2, dto.getLikeCount());
        assertEquals("2 minutes ago", dto.getTimeAgo());

        // Test setters
        dto.setUserProfileName("Updated User");
        assertEquals("Updated User", dto.getUserProfileName());
    }

    @Test
    void testUpdatePostDto() {
        UUID postId = UUID.randomUUID();
        UUID userProfileId = UUID.randomUUID();

        UpdatePostDto dto = UpdatePostDto.builder()
                .id(postId)
                .userProfileId(userProfileId)
                .imageUrl("https://example.com/updated.jpg")
                .caption("Updated Caption")
                .build();

        assertNotNull(dto);
        assertEquals(postId, dto.getId());
        assertEquals(userProfileId, dto.getUserProfileId());
        assertEquals("https://example.com/updated.jpg", dto.getImageUrl());
        assertEquals("Updated Caption", dto.getCaption());
    }

    @Test
    void testCreateUserDto() {
        CreateUserDto dto = CreateUserDto.builder()
                .name("Test User")
                .nickname("testuser")
                .birthdate(LocalDate.of(1995, 5, 15))
                .hobbies("Reading, Gaming")
                .gender("MALE")
                .location("Jakarta")
                .bio("Test bio")
                .email("test@example.com")
                .phoneNumber("1234567890")
                .interests("Technology, Music")
                .build();

        assertNotNull(dto);
        assertEquals("Test User", dto.getName());
        assertEquals("testuser", dto.getNickname());
        assertEquals(LocalDate.of(1995, 5, 15), dto.getBirthdate());
        assertEquals("Reading, Gaming", dto.getHobbies());
        assertEquals("MALE", dto.getGender());
        assertEquals("Jakarta", dto.getLocation());
        assertEquals("Test bio", dto.getBio());
        assertEquals("test@example.com", dto.getEmail());
        assertEquals("1234567890", dto.getPhoneNumber());
        assertEquals("Technology, Music", dto.getInterests());
    }

    @Test
    void testReadUserProfileDto() {
        UUID userId = UUID.randomUUID();
        LocalDate birthdate = LocalDate.of(1995, 5, 15);
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = LocalDateTime.now();

        ReadUserProfileDto dto = ReadUserProfileDto.builder()
                .id(userId)
                .name("Test User")
                .nickname("testuser")
                .email("test@example.com")
                .phoneNumber("1234567890")
                .birthdate(birthdate)
                .age(28)
                .ageGroup("26-30")
                .gender("MALE")
                .location("Jakarta")
                .bio("Test bio")
                .hobbies("Reading")
                .interests("Technology")
                .isActive(true)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .build();

        assertNotNull(dto);
        assertEquals(userId, dto.getId());
        assertEquals("Test User", dto.getName());
        assertEquals("testuser", dto.getNickname());
        assertEquals("test@example.com", dto.getEmail());
        assertEquals("1234567890", dto.getPhoneNumber());
        assertEquals(birthdate, dto.getBirthdate());
        assertEquals(28, dto.getAge());
        assertEquals("26-30", dto.getAgeGroup());
        assertEquals("MALE", dto.getGender());
        assertEquals("Jakarta", dto.getLocation());
        assertEquals("Test bio", dto.getBio());
        assertEquals("Reading", dto.getHobbies());
        assertEquals("Technology", dto.getInterests());
        assertTrue(dto.isActive());
        assertEquals(createdAt, dto.getCreatedAt());
        assertEquals(updatedAt, dto.getUpdatedAt());
    }

    @Test
    void testUpdateUserDto() {
        UUID userId = UUID.randomUUID();

        UpdateUserDto dto = UpdateUserDto.builder()
                .id(userId)
                .name("Updated User")
                .nickname("updateduser")
                .birthdate(LocalDate.of(1990, 1, 1))
                .hobbies("Writing, Cooking")
                .gender("FEMALE")
                .location("Bandung")
                .bio("Updated bio")
                .email("updated@example.com")
                .phoneNumber("0987654321")
                .interests("Art, Food")
                .isActive(true)
                .build();

        assertNotNull(dto);
        assertEquals(userId, dto.getId());
        assertEquals("Updated User", dto.getName());
        assertEquals("updateduser", dto.getNickname());
        assertEquals(LocalDate.of(1990, 1, 1), dto.getBirthdate());
        assertEquals("Writing, Cooking", dto.getHobbies());
        assertEquals("FEMALE", dto.getGender());
        assertEquals("Bandung", dto.getLocation());
        assertEquals("Updated bio", dto.getBio());
        assertEquals("updated@example.com", dto.getEmail());
        assertEquals("0987654321", dto.getPhoneNumber());
        assertEquals("Art, Food", dto.getInterests());
        assertTrue(dto.isActive());
    }
}