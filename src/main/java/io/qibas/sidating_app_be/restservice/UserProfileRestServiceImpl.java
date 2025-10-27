package io.qibas.sidating_app_be.restservice;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.repository.UserProfileRepository;
import io.qibas.sidating_app_be.restdto.request.userprofile.AddUserProfileRequestDTO;
import io.qibas.sidating_app_be.restdto.request.userprofile.UpdateUserProfileRequestDTO;
import io.qibas.sidating_app_be.restdto.response.userprofile.UserProfileResponseDTO;

@Service
public class UserProfileRestServiceImpl implements UserProfileRestService {

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Override
    public UserProfileResponseDTO createUserProfile(AddUserProfileRequestDTO dto) {
        UserProfile userProfile = UserProfile.builder()
                .id(UUID.randomUUID())
                .name(dto.getName())
                .nickname(dto.getNickname())
                .birthdate(dto.getBirthdate())
                .hobbies(convertListToString(dto.getHobbies()))
                .gender(dto.getGender())
                .location(dto.getLocation())
                .bio(dto.getBio())
                .email(dto.getEmail())
                .phoneNumber(dto.getPhoneNumber())
                .interests(convertListToString(dto.getInterests()))
                .build();

        return convertToUserProfileResponseDTO(userProfileRepository.save(userProfile));
    }

    @Override
    public List<UserProfileResponseDTO> getAllUserProfile() {
        List<UserProfile> allUserProfiles = userProfileRepository.findAllActive(); // ✅ Sesuaikan dengan repository baru

        return allUserProfiles.stream()
                .map(userProfile -> convertToUserProfileResponseDTO(userProfile))
                .collect(Collectors.toList());
    }

    @Override
    public List<UserProfileResponseDTO> searchUserProfileByName(String name) {
        List<UserProfile> userProfiles;

        // If search term is empty or null, return all active profiles
        if (name == null || name.trim().isEmpty()) {
            userProfiles = userProfileRepository.findAllActive(); // ✅ Sesuaikan dengan repository baru
        } else {
            // Search by name containing (case-insensitive)
            userProfiles = userProfileRepository.findByNameContainingIgnoreCaseAndIsActiveTrueAndDeletedAtIsNull(name.trim());
        }

        // Convert to DTOs
        return userProfiles.stream()
                .map(userProfile -> convertToUserProfileResponseDTO(userProfile))
                .collect(Collectors.toList());
    }

    @Override
    public UserProfileResponseDTO getUserProfile(UUID id) {
        UserProfile userProfile = userProfileRepository.findActiveById(id).orElse(null); // ✅ Sesuaikan dengan repository baru
        if (userProfile == null) {
            return null;
        }
        return convertToUserProfileResponseDTO(userProfile);
    }

    @Override
    public UserProfileResponseDTO updateUserProfile(UpdateUserProfileRequestDTO updateUserDto) {
        System.out.println("=== UPDATE SERVICE CALLED ===");
        System.out.println("ID: " + updateUserDto.getId());
        System.out.println("DTO isActive: " + updateUserDto.isActive());
        
        // ✅ FIX: Gunakan findActiveUserProfileById() untuk hanya ambil profile yang aktif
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
                .hobbies(convertListToString(updateUserDto.getHobbies()))
                .gender(updateUserDto.getGender())
                .location(updateUserDto.getLocation())
                .bio(updateUserDto.getBio())
                .email(updateUserDto.getEmail())
                .phoneNumber(updateUserDto.getPhoneNumber())
                .interests(convertListToString(updateUserDto.getInterests()))
                // ✅ FIX: JANGAN ubah isActive untuk operasi update - tetap true
                .isActive(true) // Selalu tetap aktif untuk operasi update
                .build();

        System.out.println("Saving profile with isActive: " + userProfile.isActive());
        return convertToUserProfileResponseDTO(userProfileRepository.save(userProfile));
    }

    @Override
    public UserProfileResponseDTO deleteUserProfile(UUID id) {
        System.out.println("=== DELETE SERVICE CALLED ===");
        System.out.println("ID: " + id);
        
        // ✅ Gunakan findActiveUserProfileById() untuk konsistensi
        UserProfile userProfile = userProfileRepository.findActiveById(id).orElse(null);
        if (userProfile == null) {
            System.out.println("Profile not found or already deleted for ID: " + id);
            return null;
        }

        System.out.println("Deleting profile: " + userProfile.getName());
        
        // Soft delete
        userProfile.setDeletedAt(LocalDateTime.now());
        userProfile.setActive(false); // ✅ Perbaiki method call untuk set isActive = false
        
        // Handle associated posts
        if (userProfile.getPosts() != null) {
            userProfile.getPosts().forEach(post -> {
                post.setDeletedAt(LocalDateTime.now());
                post.setIsActive(false);
            });
        }
        
        return convertToUserProfileResponseDTO(userProfileRepository.save(userProfile));
    }

    private String convertListToString(List<String> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        return String.join(", ", list);
    }

    private UserProfileResponseDTO convertToUserProfileResponseDTO(UserProfile userProfile) {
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

        return UserProfileResponseDTO.builder()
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