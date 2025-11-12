package io.qibas.sidating_app_be.restdto.response.userprofile;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

public class UserProfileResponseDTOTest {

    @Test
    public void testBuilderAndGetters() {
        UUID id = UUID.randomUUID();
        String name = "Test User";
        String nickname = "tester";
        LocalDate birthdate = LocalDate.of(1990, 1, 1);
        Integer age = 33;
        String ageGroup = "26-35";
        String hobbies = "Reading, Gaming";
        String gender = "MALE";
        String location = "Jakarta";
        String bio = "This is a test bio";
        String email = "test@example.com";
        String phoneNumber = "08123456789";
        String interests = "Technology, Music";
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = LocalDateTime.now();
        Boolean isActive = true;

        UserProfileResponseDTO dto = UserProfileResponseDTO.builder()
                .id(id)
                .name(name)
                .nickname(nickname)
                .birthdate(birthdate)
                .age(age)
                .ageGroup(ageGroup)
                .hobbies(hobbies)
                .gender(gender)
                .location(location)
                .bio(bio)
                .email(email)
                .phoneNumber(phoneNumber)
                .interests(interests)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .isActive(isActive)
                .build();

        assertEquals(id, dto.getId());
        assertEquals(name, dto.getName());
        assertEquals(nickname, dto.getNickname());
        assertEquals(birthdate, dto.getBirthdate());
        assertEquals(age, dto.getAge());
        assertEquals(ageGroup, dto.getAgeGroup());
        assertEquals(hobbies, dto.getHobbies());
        assertEquals(gender, dto.getGender());
        assertEquals(location, dto.getLocation());
        assertEquals(bio, dto.getBio());
        assertEquals(email, dto.getEmail());
        assertEquals(phoneNumber, dto.getPhoneNumber());
        assertEquals(interests, dto.getInterests());
        assertEquals(createdAt, dto.getCreatedAt());
        assertEquals(updatedAt, dto.getUpdatedAt());
        assertEquals(isActive, dto.isActive());
    }

    @Test
    public void testNoArgsConstructor() {
        UserProfileResponseDTO dto = new UserProfileResponseDTO();
        assertNull(dto.getId());
        assertNull(dto.getName());
        assertNull(dto.getNickname());
        assertNull(dto.getBirthdate());
        assertNull(dto.getAge());
        assertNull(dto.getAgeGroup());
        assertNull(dto.getHobbies());
        assertNull(dto.getGender());
        assertNull(dto.getLocation());
        assertNull(dto.getBio());
        assertNull(dto.getEmail());
        assertNull(dto.getPhoneNumber());
        assertNull(dto.getInterests());
        assertNull(dto.getCreatedAt());
        assertNull(dto.getUpdatedAt());
        assertNull(dto.isActive());
    }

    @Test
    public void testAllArgsConstructor() {
        UUID id = UUID.randomUUID();
        String name = "Test User";
        String nickname = "tester";
        LocalDate birthdate = LocalDate.of(1990, 1, 1);
        Integer age = 33;
        String ageGroup = "26-35";
        String hobbies = "Reading, Gaming";
        String gender = "MALE";
        String location = "Jakarta";
        String bio = "This is a test bio";
        String email = "test@example.com";
        String phoneNumber = "08123456789";
        String interests = "Technology, Music";
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = LocalDateTime.now();
        Boolean isActive = true;            
        String roleName = "USER";

        UserProfileResponseDTO dto = new UserProfileResponseDTO(
                id, name, nickname, birthdate, age, ageGroup, hobbies, gender,
                location, bio, email, phoneNumber, interests, createdAt, updatedAt, isActive, roleName);

        assertEquals(id, dto.getId());
        assertEquals(name, dto.getName());
        assertEquals(nickname, dto.getNickname());
        assertEquals(birthdate, dto.getBirthdate());
        assertEquals(age, dto.getAge());
        assertEquals(ageGroup, dto.getAgeGroup());
        assertEquals(hobbies, dto.getHobbies());
        assertEquals(gender, dto.getGender());
        assertEquals(location, dto.getLocation());
        assertEquals(bio, dto.getBio());
        assertEquals(email, dto.getEmail());
        assertEquals(phoneNumber, dto.getPhoneNumber());
        assertEquals(interests, dto.getInterests());
        assertEquals(createdAt, dto.getCreatedAt());
        assertEquals(updatedAt, dto.getUpdatedAt());
        assertEquals(isActive, dto.isActive());
        assertEquals(roleName, dto.getRoleName());
    }

    @Test
    public void testSetters() {
        UUID id = UUID.randomUUID();
        String name = "Test User";
        String email = "test@example.com";

        UserProfileResponseDTO dto = new UserProfileResponseDTO();
        dto.setId(id);
        dto.setName(name);
        dto.setEmail(email);

        assertEquals(id, dto.getId());
        assertEquals(name, dto.getName());
        assertEquals(email, dto.getEmail());
    }

    @Test
    public void testEqualsAndHashCode() {
        UUID id = UUID.randomUUID();
        
        UserProfileResponseDTO dto1 = UserProfileResponseDTO.builder()
                .id(id)
                .name("Test User")
                .email("test@example.com")
                .build();
                
        UserProfileResponseDTO dto2 = UserProfileResponseDTO.builder()
                .id(id)
                .name("Test User")
                .email("test@example.com")
                .build();
                
        UserProfileResponseDTO dto3 = UserProfileResponseDTO.builder()
                .id(UUID.randomUUID())
                .name("Different User")
                .email("different@example.com")
                .build();
                
        // Test equals
        assertEquals(dto1, dto2);
        assertNotEquals(dto1, dto3);
        
        // Test hashCode
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertNotEquals(dto1.hashCode(), dto3.hashCode());
    }

    @Test
    public void testToString() {
        UUID id = UUID.randomUUID();
        String name = "Test User";
        String email = "test@example.com";

        UserProfileResponseDTO dto = UserProfileResponseDTO.builder()
                .id(id)
                .name(name)
                .email(email)
                .build();

        String toString = dto.toString();
        
        assertTrue(toString.contains(id.toString()));
        assertTrue(toString.contains(name));
        assertTrue(toString.contains(email));
    }
}