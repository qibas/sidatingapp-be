package io.qibas.sidating_app_be.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UserProfileTest {

    private UserProfile userProfile;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        
        userProfile = UserProfile.builder()
                .id(userId)
                .name("Test User")
                .nickname("Tester")
                .email("test@example.com")
                .phoneNumber("0811223344")
                .birthdate(LocalDate.of(2000, 1, 1))
                .gender("MALE")
                .location("Jakarta")
                .bio("Test Bio")
                .hobbies("Reading")
                .interests("Technology")
                .isActive(true)
                .build();
    }

    @Test
    void testOnCreate() {
        // ✅ Test @PrePersist method onCreate()
        UserProfile newProfile = new UserProfile();
        newProfile.onCreate(); // Manually call to test

        assertNotNull(newProfile.getCreatedAt());
        assertNotNull(newProfile.getUpdatedAt());
        assertEquals(newProfile.getCreatedAt(), newProfile.getUpdatedAt());
        
        // Test that createdAt and updatedAt are set to current time (within 1 second)
        LocalDateTime now = LocalDateTime.now();
        assertTrue(newProfile.getCreatedAt().isBefore(now.plusSeconds(1)));
        assertTrue(newProfile.getCreatedAt().isAfter(now.minusSeconds(1)));
    }

    @Test
    void testOnUpdate() {
        // ✅ Test @PreUpdate method onUpdate()
        LocalDateTime originalCreatedAt = LocalDateTime.now().minusHours(1);
        LocalDateTime originalUpdatedAt = LocalDateTime.now().minusMinutes(30);
        
        userProfile.setCreatedAt(originalCreatedAt);
        userProfile.setUpdatedAt(originalUpdatedAt);
        
        // Simulate update
        userProfile.onUpdate(); // Manually call to test
        
        // createdAt should remain unchanged
        assertEquals(originalCreatedAt, userProfile.getCreatedAt());
        
        // updatedAt should be updated to current time
        assertNotEquals(originalUpdatedAt, userProfile.getUpdatedAt());
        assertTrue(userProfile.getUpdatedAt().isAfter(originalUpdatedAt));
        
        // updatedAt should be close to current time (within 1 second)
        LocalDateTime now = LocalDateTime.now();
        assertTrue(userProfile.getUpdatedAt().isBefore(now.plusSeconds(1)));
        assertTrue(userProfile.getUpdatedAt().isAfter(now.minusSeconds(1)));
    }

    @Test
    void testIsDeletedWhenNull() {
        // ✅ Test isDeleted() when deletedAt is null
        userProfile.setDeletedAt(null);
        
        assertFalse(userProfile.isDeleted());
    }

    @Test
    void testIsDeletedWhenNotNull() {
        // ✅ Test isDeleted() when deletedAt is set
        LocalDateTime deletedTime = LocalDateTime.now();
        userProfile.setDeletedAt(deletedTime);
        
        assertTrue(userProfile.isDeleted());
    }

    @Test
    void testUserProfileBuilderAndGetters() {
        // ✅ Test builder pattern and getters untuk coverage lengkap
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = LocalDateTime.now();
        LocalDateTime deletedAt = LocalDateTime.now();
        
        UserProfile testProfile = UserProfile.builder()
                .id(userId)
                .name("Test Name")
                .nickname("TestNick")
                .email("test@test.com")
                .phoneNumber("0899887766")
                .birthdate(LocalDate.of(1995, 5, 5))
                .gender("FEMALE")
                .location("Bandung")
                .bio("Test Bio")
                .hobbies("Testing")
                .interests("Quality")
                .isActive(true)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .deletedAt(deletedAt)
                .build();

        assertEquals(userId, testProfile.getId());
        assertEquals("Test Name", testProfile.getName());
        assertEquals("TestNick", testProfile.getNickname());
        assertEquals("test@test.com", testProfile.getEmail());
        assertEquals("0899887766", testProfile.getPhoneNumber());
        assertEquals(LocalDate.of(1995, 5, 5), testProfile.getBirthdate());
        assertEquals("FEMALE", testProfile.getGender());
        assertEquals("Bandung", testProfile.getLocation());
        assertEquals("Test Bio", testProfile.getBio());
        assertEquals("Testing", testProfile.getHobbies());
        assertEquals("Quality", testProfile.getInterests());
        assertTrue(testProfile.isActive()); // ✅ isActive() bukan getIsActive()
        assertEquals(createdAt, testProfile.getCreatedAt());
        assertEquals(updatedAt, testProfile.getUpdatedAt());
        assertEquals(deletedAt, testProfile.getDeletedAt());
    }

    @Test
    void testUserProfileSetters() {
        // ✅ Test setters untuk coverage lengkap
        UUID newUserId = UUID.randomUUID();
        LocalDate newBirthdate = LocalDate.of(1990, 12, 31);
        LocalDateTime newCreatedAt = LocalDateTime.now();
        LocalDateTime newUpdatedAt = LocalDateTime.now();
        LocalDateTime newDeletedAt = LocalDateTime.now();

        userProfile.setId(newUserId);
        userProfile.setName("New Name");
        userProfile.setNickname("NewNick");
        userProfile.setEmail("new@example.com");
        userProfile.setPhoneNumber("0888999000");
        userProfile.setBirthdate(newBirthdate);
        userProfile.setGender("FEMALE");
        userProfile.setLocation("Surabaya");
        userProfile.setBio("New Bio");
        userProfile.setHobbies("New Hobbies");
        userProfile.setInterests("New Interests");
        userProfile.setActive(false); // ✅ setIsActive() untuk boolean
        userProfile.setCreatedAt(newCreatedAt);
        userProfile.setUpdatedAt(newUpdatedAt);
        userProfile.setDeletedAt(newDeletedAt);

        assertEquals(newUserId, userProfile.getId());
        assertEquals("New Name", userProfile.getName());
        assertEquals("NewNick", userProfile.getNickname());
        assertEquals("new@example.com", userProfile.getEmail());
        assertEquals("0888999000", userProfile.getPhoneNumber());
        assertEquals(newBirthdate, userProfile.getBirthdate());
        assertEquals("FEMALE", userProfile.getGender());
        assertEquals("Surabaya", userProfile.getLocation());
        assertEquals("New Bio", userProfile.getBio());
        assertEquals("New Hobbies", userProfile.getHobbies());
        assertEquals("New Interests", userProfile.getInterests());
        assertFalse(userProfile.isActive()); // ✅ isActive() bukan getIsActive()
        assertEquals(newCreatedAt, userProfile.getCreatedAt());
        assertEquals(newUpdatedAt, userProfile.getUpdatedAt());
        assertEquals(newDeletedAt, userProfile.getDeletedAt());
    }

    @Test
    void testUserProfileNoArgsConstructor() {
        // ✅ Test no-args constructor
        UserProfile emptyProfile = new UserProfile();
        
        assertNull(emptyProfile.getId());
        assertNull(emptyProfile.getName());
        assertNull(emptyProfile.getNickname());
        assertNull(emptyProfile.getEmail());
        assertNull(emptyProfile.getPhoneNumber());
        assertNull(emptyProfile.getBirthdate());
        assertNull(emptyProfile.getGender());
        assertNull(emptyProfile.getLocation());
        assertNull(emptyProfile.getBio());
        assertNull(emptyProfile.getHobbies());
        assertNull(emptyProfile.getInterests());
        // ✅ Untuk primitive boolean, default value adalah false
        assertFalse(emptyProfile.isActive());
        assertNull(emptyProfile.getCreatedAt());
        assertNull(emptyProfile.getUpdatedAt());
        assertNull(emptyProfile.getDeletedAt());
    }

    // @Test
    // void testUserProfileAllArgsConstructor() {
    //     // ✅ Test all-args constructor
    //     LocalDateTime createdAt = LocalDateTime.now();
    //     LocalDateTime updatedAt = LocalDateTime.now();
    //     LocalDateTime deletedAt = LocalDateTime.now();
        
    //     UserProfile allArgsProfile = new UserProfile(
    //             userId,
    //             "All Args Name",
    //             "AllArgsNick",
    //             "allargs@example.com",
    //             "0777888999",
    //             LocalDate.of(1988, 8, 8),
    //             "MALE",
    //             "Medan",
    //             "All Args Bio",
    //             "All Args Hobbies",
    //             "All Args Interests",
    //             true,
    //             createdAt,
    //             updatedAt,
    //             deletedAt
    //     );

    //     assertEquals(userId, allArgsProfile.getId());
    //     assertEquals("All Args Name", allArgsProfile.getName());
    //     assertEquals("AllArgsNick", allArgsProfile.getNickname());
    //     assertEquals("allargs@example.com", allArgsProfile.getEmail());
    //     assertEquals("0777888999", allArgsProfile.getPhoneNumber());
    //     assertEquals(LocalDate.of(1988, 8, 8), allArgsProfile.getBirthdate());
    //     assertEquals("MALE", allArgsProfile.getGender());
    //     assertEquals("Medan", allArgsProfile.getLocation());
    //     assertEquals("All Args Bio", allArgsProfile.getBio());
    //     assertEquals("All Args Hobbies", allArgsProfile.getHobbies());
    //     assertEquals("All Args Interests", allArgsProfile.getInterests());
    //     assertTrue(allArgsProfile.isActive());
    //     assertEquals(createdAt, allArgsProfile.getCreatedAt());
    //     assertEquals(updatedAt, allArgsProfile.getUpdatedAt());
    //     assertEquals(deletedAt, allArgsProfile.getDeletedAt());
    // }

    @Test
    void testUserProfileEqualsAndHashCode() {
        // ✅ Test equals dan hashCode (Lombok generated)
        UserProfile profile1 = UserProfile.builder()
                .id(userId)
                .name("Test User")
                .nickname("Tester")
                .email("test@example.com")
                .phoneNumber("0811223344")
                .birthdate(LocalDate.of(2000, 1, 1))
                .gender("MALE")
                .isActive(true)
                .build();

        UserProfile profile2 = UserProfile.builder()
                .id(userId)
                .name("Test User")
                .nickname("Tester")
                .email("test@example.com")
                .phoneNumber("0811223344")
                .birthdate(LocalDate.of(2000, 1, 1))
                .gender("MALE")
                .isActive(true)
                .build();

        assertEquals(profile1, profile2);
        assertEquals(profile1.hashCode(), profile2.hashCode());
    }

    @Test
    void testUserProfileToString() {
        // ✅ Test toString method (Lombok generated)
        String profileString = userProfile.toString();
        
        assertNotNull(profileString);
        assertTrue(profileString.contains("UserProfile"));
        assertTrue(profileString.contains(userId.toString()));
        assertTrue(profileString.contains("Test User"));
        assertTrue(profileString.contains("test@example.com"));
    }

    @Test
    void testToBuilder() {
        // ✅ Test toBuilder() method
        UserProfile modifiedProfile = userProfile.toBuilder()
                .name("Modified Name")
                .email("modified@example.com")
                .location("Modified Location")
                .build();

        assertEquals("Modified Name", modifiedProfile.getName());
        assertEquals("modified@example.com", modifiedProfile.getEmail());
        assertEquals("Modified Location", modifiedProfile.getLocation());
        
        // Other fields should remain the same
        assertEquals(userProfile.getNickname(), modifiedProfile.getNickname());
        assertEquals(userProfile.getPhoneNumber(), modifiedProfile.getPhoneNumber());
        assertEquals(userProfile.getBirthdate(), modifiedProfile.getBirthdate());
        assertEquals(userProfile.getGender(), modifiedProfile.getGender());
    }

    @Test
    void testLifecycleMethodsIntegration() {
        // ✅ Test integration of lifecycle methods
        UserProfile newProfile = new UserProfile();
        
        // Test onCreate sets both timestamps
        newProfile.onCreate();
        LocalDateTime originalCreated = newProfile.getCreatedAt();
        LocalDateTime originalUpdated = newProfile.getUpdatedAt();
        
        assertNotNull(originalCreated);
        assertNotNull(originalUpdated);
        assertEquals(originalCreated, originalUpdated);
        
        // Wait a bit and test onUpdate only changes updatedAt
        try {
            Thread.sleep(10); // Small delay to ensure different timestamps
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        newProfile.onUpdate();
        
        assertEquals(originalCreated, newProfile.getCreatedAt()); // Should not change
        assertNotEquals(originalUpdated, newProfile.getUpdatedAt()); // Should change
        assertTrue(newProfile.getUpdatedAt().isAfter(originalUpdated));
        
        // Test isDeleted after setting deletedAt
        assertFalse(newProfile.isDeleted());
        newProfile.setDeletedAt(LocalDateTime.now());
        assertTrue(newProfile.isDeleted());
    }

    @Test
    void testIsActiveToggle() {
        // ✅ Test toggle isActive functionality
        assertTrue(userProfile.isActive()); // Initially true from setUp()
        
        userProfile.setActive(false);
        assertFalse(userProfile.isActive());
        
        userProfile.setActive(true);
        assertTrue(userProfile.isActive());
    }

    @Test
    void testUserProfileMutableFields() {
        // ✅ Test semua field yang bisa di-update
        String newName = "Updated Name";
        String newEmail = "updated@example.com";
        String newLocation = "Updated Location";
        
        userProfile.setName(newName);
        userProfile.setEmail(newEmail);
        userProfile.setLocation(newLocation);
        userProfile.setActive(false);
        
        assertEquals(newName, userProfile.getName());
        assertEquals(newEmail, userProfile.getEmail());
        assertEquals(newLocation, userProfile.getLocation());
        assertFalse(userProfile.isActive());
    }

    @Test
    void testUserProfileWithNullValues() {
        // ✅ Test handling of null values
        UserProfile profileWithNulls = UserProfile.builder()
                .id(userId)
                .name(null)
                .nickname(null)
                .email(null)
                .phoneNumber(null)
                .birthdate(null)
                .gender(null)
                .location(null)
                .bio(null)
                .hobbies(null)
                .interests(null)
                .isActive(false)
                .createdAt(null)
                .updatedAt(null)
                .deletedAt(null)
                .build();

        assertEquals(userId, profileWithNulls.getId());
        assertNull(profileWithNulls.getName());
        assertNull(profileWithNulls.getEmail());
        assertNull(profileWithNulls.getBirthdate());
        assertFalse(profileWithNulls.isActive());
        assertNull(profileWithNulls.getCreatedAt());
        assertFalse(profileWithNulls.isDeleted()); // deletedAt is null
    }
}
