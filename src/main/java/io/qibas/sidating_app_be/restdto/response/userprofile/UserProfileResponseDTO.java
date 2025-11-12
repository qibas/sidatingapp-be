package io.qibas.sidating_app_be.restdto.response.userprofile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;
import java.time.LocalDate;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserProfileResponseDTO {
    private UUID id;
    private String name;
    private String nickname;
    private LocalDate birthdate;
    private Integer age;
    private String ageGroup;
    private String hobbies;
    private String gender;
    private String location;
    private String bio;     
    private String email;
    private String phoneNumber;
    private String interests;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean isActive;
    private String roleName;
}
