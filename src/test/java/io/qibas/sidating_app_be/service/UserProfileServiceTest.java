package io.qibas.sidating_app_be.service;

import io.qibas.sidating_app_be.model.UserProfile;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class UserProfileServiceTest {
    private UserProfileServiceImpl service;
    private UserProfile user1, user2, notExist, userNullId;

    @BeforeEach
    void setUp() {
        service = new UserProfileServiceImpl();
        user1 = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("A")
                .gender("MALE")
                .birthdate(LocalDate.of(2000, 1, 1))
                .build();
        user2 = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("B")
                .gender("FEMALE")
                .birthdate(LocalDate.of(2001, 2, 2))
                .build();
        notExist = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("Ghost")
                .gender("MALE")
                .birthdate(LocalDate.of(1990, 1, 1))
                .build();
        userNullId = UserProfile.builder()
                .id(null)
                .name("NullId")
                .gender("MALE")
                .birthdate(LocalDate.of(1990, 1, 1))
                .build();
    }

    @Test
    void testCreateAndGetUserProfile() {
        service.createUserProfile(user1);
        service.createUserProfile(user2);
        assertEquals(2, service.getAllUserProfile().size());
        assertEquals(user1.getName(), service.getUserProfile(user1.getId()).getName());
    }

    @Test
    void testUpdateUserProfile() {
        service.createUserProfile(user1);
        user1.setName("Updated");
        UserProfile updated = service.updateUserProfile(user1);
        assertNotNull(updated);
        assertEquals("Updated", updated.getName());
        assertNull(service.updateUserProfile(notExist));
        assertNull(service.updateUserProfile(userNullId));
    }

    @Test
    void testDeleteUserProfile() {
        service.createUserProfile(user1);
        UserProfile deleted = service.deleteProfile(user1.getId());
        assertNotNull(deleted);
        assertNull(service.getUserProfile(user1.getId()));            
        assertNull(service.deleteProfile(UUID.randomUUID()));
        assertNull(service.deleteProfile(null));
    }

    @Test
    void testGenerateMatchScore_SameGender() {
        UserProfile user1 = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("A")
                .gender("MALE")
                .build();
        UserProfile user2 = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("B")
                .gender("MALE")
                .build();

        UserProfile.MatchScore matchScore = service.generateMatchScore(user1, user2);
        assertNotNull(matchScore);
        assertTrue(matchScore.getScore() >= 0 && matchScore.getScore() < 50);
    }

    @Test
    void testGenerateMatchScore_DifferentGender() {
        UserProfile user1 = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("A")
                .gender("MALE")
                .build();
        UserProfile user2 = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("B")
                .gender("FEMALE")
                .build();

        UserProfile.MatchScore matchScore = service.generateMatchScore(user1, user2);
        assertNotNull(matchScore);
        assertTrue(matchScore.getScore() >= 50 && matchScore.getScore() <= 100);
    }
}