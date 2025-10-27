package io.qibas.sidating_app_be.repository;

import io.qibas.sidating_app_be.model.UserProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class UserProfileRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserProfileRepository userProfileRepository;

    private UserProfile activeUserProfile;
    private UserProfile deletedUserProfile;
    private UserProfile inactiveUserProfile;

    @BeforeEach
    void setUp() {
        activeUserProfile = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("Active User")
                .nickname("activeuser")
                .email("active@example.com")
                .phoneNumber("1111111111")
                .birthdate(LocalDate.of(1995, 1, 1))
                .gender("MALE")
                .location("Jakarta")
                .bio("Active user bio")
                .hobbies("Reading")
                .interests("Technology")
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        deletedUserProfile = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("Deleted User")
                .nickname("deleteduser")
                .email("deleted@example.com")
                .phoneNumber("2222222222")
                .birthdate(LocalDate.of(1990, 1, 1))
                .gender("FEMALE")
                .location("Bandung")
                .bio("Deleted user bio")
                .hobbies("Writing")
                .interests("Art")
                .isActive(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .deletedAt(LocalDateTime.now())
                .build();

        inactiveUserProfile = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("Inactive User")
                .nickname("inactiveuser")
                .email("inactive@example.com")
                .phoneNumber("3333333333")
                .birthdate(LocalDate.of(1985, 1, 1))
                .gender("MALE")
                .location("Surabaya")
                .bio("Inactive user bio")
                .hobbies("Gaming")
                .interests("Sports")
                .isActive(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        entityManager.persist(activeUserProfile);
        entityManager.persist(deletedUserProfile);
        entityManager.persist(inactiveUserProfile);
        entityManager.flush();
    }

    @Test
    void testFindAllActive() {
        List<UserProfile> result = userProfileRepository.findAllActive();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Active User", result.get(0).getName());
        assertTrue(result.get(0).isActive());
        assertNull(result.get(0).getDeletedAt());
    }

    @Test
    void testFindActiveById() {
        Optional<UserProfile> result = userProfileRepository.findActiveById(activeUserProfile.getId());

        assertTrue(result.isPresent());
        assertEquals("Active User", result.get().getName());
        assertTrue(result.get().isActive());
    }

    @Test
    void testFindActiveByIdNotFound() {
        Optional<UserProfile> result = userProfileRepository.findActiveById(deletedUserProfile.getId());

        assertFalse(result.isPresent());
    }

    @Test
    void testFindByNameContainingIgnoreCaseAndIsActiveTrueAndDeletedAtIsNull() {
        List<UserProfile> result = userProfileRepository
                .findByNameContainingIgnoreCaseAndIsActiveTrueAndDeletedAtIsNull("Active");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Active User", result.get(0).getName());
    }

    @Test
    void testFindByNameContainingIgnoreCaseAndIsActiveTrueAndDeletedAtIsNullNotFound() {
        List<UserProfile> result = userProfileRepository
                .findByNameContainingIgnoreCaseAndIsActiveTrueAndDeletedAtIsNull("Deleted");

        assertNotNull(result);
        assertEquals(0, result.size());
    }
}