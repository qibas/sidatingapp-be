package io.qibas.sidating_app_be.service;

import io.qibas.sidating_app_be.dto.user.CreateUserDto;
import io.qibas.sidating_app_be.dto.user.ReadUserProfileDto;
import io.qibas.sidating_app_be.dto.user.UpdateUserDto;
import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.repository.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;



import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
@Service
public class UserProfileServiceImpl implements UserProfileService {

    @Autowired
    private UserProfileRepository userProfileRepository;



    @Override
    public UserProfile createUserProfile(CreateUserDto dto) {
        UserProfile userProfile = UserProfile.builder()
                .id(UUID.randomUUID())
                .name(dto.getName())
                .nickname(dto.getNickname())
                .birthdate(dto.getBirthdate())
                .hobbies(dto.getHobbies())
                .gender(dto.getGender())
                .location(dto.getLocation())
                .bio(dto.getBio())
                .email(dto.getEmail())
                .phoneNumber(dto.getPhoneNumber())
                .interests(dto.getInterests())
                .isActive(dto.getIsActive() != null ? dto.getIsActive() : true) 
                .build();

        return userProfileRepository.save(userProfile);
    }

    @Override
    public List<UserProfile> getAllUserProfile() {
        return userProfileRepository.findAllActive(); // ✅ Sesuaikan dengan repository baru
    }

    @Override
    public List<ReadUserProfileDto> getAllUserProfileDto() {
        List<UserProfile> allUserProfiles = userProfileRepository.findAllActive(); // ✅ Sesuaikan dengan repository baru
        
        return allUserProfiles.stream()
                .map(this::convertToReadUserProfileDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ReadUserProfileDto> searchUserProfilesByName(String name) {
        List<UserProfile> userProfiles;
        
        // If search term is empty or null, return all profiles
        if (name == null || name.trim().isEmpty()) {
            userProfiles = userProfileRepository.findAllActive(); // ✅ Sesuaikan dengan repository baru
        } else {
            // Search by name containing (case insensitive)
            userProfiles = userProfileRepository.findByNameContainingIgnoreCaseAndIsActiveTrueAndDeletedAtIsNull(name.trim()); // ✅ Sesuaikan dengan repository baru
        }
        
        // Convert to DTOs
        return userProfiles.stream()
                .map(this::convertToReadUserProfileDto)
                .collect(Collectors.toList());
    }

    @Override
    public UserProfile getUserProfile(UUID id) {
        return userProfileRepository.findActiveById(id).orElse(null); // ✅ Sesuaikan dengan repository baru
    }

    @Override
    public ReadUserProfileDto getUserProfileDto(UUID id) {
        UserProfile userProfile = getUserProfile(id);
        if (userProfile == null) {
            return null;
        }
        return convertToReadUserProfileDto(userProfile);
    }

    @Override
    public UserProfile updateUserProfile(UpdateUserDto updateUserDto) {
        System.out.println("=== MVC UPDATE SERVICE CALLED ===");
        System.out.println("ID: " + updateUserDto.getId());
        System.out.println("DTO isActive: " + updateUserDto.isActive());
        
        // ✅ Gunakan findActiveUserProfileById() untuk konsistensi
        UserProfile userProfile = userProfileRepository.findActiveById(updateUserDto.getId()).orElse(null);

        if (userProfile == null) {
            System.out.println("Profile not found or not active for ID: " + updateUserDto.getId());
            return null;
        }

        System.out.println("Current profile isActive: " + userProfile.isActive());

        userProfile = userProfile.toBuilder()
                .id(updateUserDto.getId())
                .name(updateUserDto.getName())
                .nickname(updateUserDto.getNickname())
                .birthdate(updateUserDto.getBirthdate())
                .hobbies(updateUserDto.getHobbies())
                .gender(updateUserDto.getGender())
                .location(updateUserDto.getLocation())
                .bio(updateUserDto.getBio())
                .email(updateUserDto.getEmail())
                .phoneNumber(updateUserDto.getPhoneNumber())
                .interests(updateUserDto.getInterests())
                // ✅ FIX: Keep isActive = true for update operations
                .isActive(true) // Selalu tetap aktif untuk operasi update
                .build();

        System.out.println("Saving profile with isActive: " + userProfile.isActive());
        return userProfileRepository.save(userProfile);
    }

    @Override
    public UserProfile deleteProfile(UUID id) {
        Optional<UserProfile> userProfileOpt = userProfileRepository.findById(id);
        if (userProfileOpt.isEmpty()) {
            return null;
        }

        UserProfile userProfile = userProfileOpt.get();
        userProfile.setDeletedAt(LocalDateTime.now());
        userProfile.setActive(false);  // ✅ Perbaiki method call

        // Delete associated posts
        if (userProfile.getPosts() != null) {
            userProfile.getPosts().forEach(post -> {
                post.setDeletedAt(LocalDateTime.now());
                post.setIsActive(false);
            });
        }

        return userProfileRepository.save(userProfile);
    }

    @Override
    public int getRandomMatchScore(UUID userId1, UUID userId2) {
        if (userId1 == null || userId2 == null || userId1.equals(userId2)) {
            return 0;
        }
        
        int score = 0;
        UserProfile user1 = getUserProfile(userId1);
        UserProfile user2 = getUserProfile(userId2);

        if (user1 == null || user2 == null) {
            return 0;
        }

        if (!user1.getGender().equals(user2.getGender())) {
            score += 50;
        }

        score += new java.util.Random().nextInt(51);

        return score;
    }

    @Override
    public String getMatchMessage(int score) {
        if (score <= 50) {
            return "Sebatas Teman";
        } else if (score <= 70) {
            return "Teman Sejati";
        } else if (score <= 90) {
            return "Cocok";
        } else {
            return "Cinta Abadi";
        }
    }

    @Override
    public String getMatchImage(int score) {
        if (score <= 50) {
            return "https://image.idntimes.com/post/20250707/1000267415_0946f347-af1f-4e17-99fd-ac4c6d8f0b33.jpg";
        } else if (score <= 70) {
            return "https://pbs.twimg.com/media/FddMGmGVIAA1TZK.jpg";
        } else if (score <= 90) {
            return "https://i.pinimg.com/736x/ce/a8/9f/cea89fdbabc6429cc0cf192245ad75a5.jpg";
        } else {
            return "https://png.pngtree.com/background/20220714/original/pngtree-romantic-love-design-with-pink-picture-image_1606181.jpg";
        }
    }

    private ReadUserProfileDto convertToReadUserProfileDto(UserProfile userProfile) {
        Integer age = null;
        String ageGroup = null;
        
        if (userProfile.getBirthdate() != null) {
            age = Period.between(userProfile.getBirthdate(), LocalDate.now()).getYears();
            
            if (age >= 18 && age <= 25) {
                ageGroup = "18-25";
            } else if (age >= 26 && age <= 35) {
                ageGroup = "26-35";
            } else if (age >= 36 && age <= 45) {
                ageGroup = "36-45";
            } else if (age > 45) {
                ageGroup = "45+";
            } else {
                ageGroup = "Under 18";
            }
        }
        
        return ReadUserProfileDto.builder()
                .id(userProfile.getId())
                .name(userProfile.getName())
                .nickname(userProfile.getNickname())
                .birthdate(userProfile.getBirthdate())
                .age(age)
                .ageGroup(ageGroup)
                .hobbies(userProfile.getHobbies())
                .gender(userProfile.getGender())
                .location(userProfile.getLocation())
                .bio(userProfile.getBio())
                .email(userProfile.getEmail())
                .phoneNumber(userProfile.getPhoneNumber())
                .interests(userProfile.getInterests())
                .createdAt(userProfile.getCreatedAt())
                .updatedAt(userProfile.getUpdatedAt())
                .isActive(userProfile.isActive()) // ✅ Perbaiki method call
                .build();
    }
}
