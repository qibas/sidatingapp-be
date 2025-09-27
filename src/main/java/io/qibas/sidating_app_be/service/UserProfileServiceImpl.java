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
import java.util.Random;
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
                .isActive(dto.getIsActive())
                .build();

        return userProfileRepository.save(userProfile);
    }

    @Override
    public List<UserProfile> getAllUserProfile() {
        return userProfileRepository.findAllNotDeleted(); 
    }

    @Override
    public UserProfile getUserProfile(UUID id) {
        return userProfileRepository.findByIdNotDeleted(id).orElse(null); 
    }

    @Override
    public UserProfile updateUserProfile(UpdateUserDto updateUserDto) {
        UserProfile existingProfile = userProfileRepository.findByIdNotDeleted(updateUserDto.getId()).orElse(null);
        if (existingProfile == null) {
            return null;
        }

        UserProfile updatedProfile = existingProfile.toBuilder()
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
                .isActive(updateUserDto.getIsActive())
                .build();

        return userProfileRepository.save(updatedProfile);
    }

    @Override
    public UserProfile deleteProfile(UUID id) {
        UserProfile userProfile = userProfileRepository.findByIdNotDeleted(id).orElse(null);
        if (userProfile == null) {
            return null;
        }

        userProfile.setDeletedAt(LocalDateTime.now());
        return userProfileRepository.save(userProfile);
    }

    @Override
    public Integer generateMatchScore(UUID user1, UUID user2) {
        int score = 0;
        Random rand = new Random();
        String profile1 = getUserProfile(user1).getGender();
        String profile2 = getUserProfile(user2).getGender();

        if (profile1 != null && profile2 != null) {
            if (profile1.equalsIgnoreCase(profile2)) {
                score = rand.nextInt(50); // 0..49
            } else {
                score = 50 + rand.nextInt(51); // 50..100
            }
        }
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
            return "https://i.pinimg.com/originals/7c/1e/8f/7c1e8f3a5d1f0b2f0d6e4a5b3e2c9f4b.jpg";
        }
    }

    @Override
    public List<ReadUserProfileDto> getAllUserProfileDto() {
        List<UserProfile> userProfiles = userProfileRepository.findAllNotDeleted();
        return userProfiles.stream()
                .map(this::mapToReadUserProfileDto)
                .collect(Collectors.toList());
    }

    @Override
    public ReadUserProfileDto getUserProfileDto(UUID id) {
        UserProfile userProfile = userProfileRepository.findByIdNotDeleted(id).orElse(null);
        if (userProfile == null) {
            return null;
        }
        return mapToReadUserProfileDto(userProfile);
    }

    @Override
    public List<ReadUserProfileDto> searchUserProfilesByName(String searchQuery) {
        List<UserProfile> userProfiles;
        
        // Jika search query kosong atau null, tampilkan semua
        if (searchQuery == null || searchQuery.trim().isEmpty()) {
            userProfiles = userProfileRepository.findAllNotDeleted();
        } else {
            // Gunakan Derived Query Methods untuk search berdasarkan nama atau nickname
            String trimmedQuery = searchQuery.trim();
            userProfiles = userProfileRepository
                    .findByNameContainingIgnoreCaseAndDeletedAtIsNullOrNicknameContainingIgnoreCaseAndDeletedAtIsNull(
                            trimmedQuery, trimmedQuery);
        }
        
        return userProfiles.stream()
                .map(this::mapToReadUserProfileDto)
                .collect(Collectors.toList());
    }

    private ReadUserProfileDto mapToReadUserProfileDto(UserProfile userProfile) {
        int age = calculateAge(userProfile.getBirthdate());
        String ageGroup = getAgeGroup(age);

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
                .isActive(userProfile.isActive())
                .build();
    }

    private int calculateAge(LocalDate birthdate) {
        if (birthdate == null) {
            return 0;
        }
        return Period.between(birthdate, LocalDate.now()).getYears();
    }

    private String getAgeGroup(int age) {
        if (age >= 18 && age <= 25) {
            return "18-25";
        } else if (age >= 26 && age <= 35) {
            return "26-35";
        } else if (age >= 36 && age <= 45) {
            return "36-45";
        } else if (age > 45) {
            return "45+";
        } else {
            return "Under 18";
        }
    }
}
