package io.qibas.sidating_app_be.dto.user;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateUserDto {
    @NotNull(message = "ID is required")
    private UUID id;

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Nickname is required")
    private String nickname;

    @NotNull(message = "Birthdate is required")
    @Past(message = "Birthdate must be in the past")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthdate;

    @Size(max = 500, message = "Hobbies must not exceed 500 characters")
    private String hobbies;

    @NotBlank(message = "Gender is required")
    private String gender;

    @Size(max = 100, message = "Location must not exceed 100 characters")
    private String location;

    @Size(max = 1000, message = "Bio must not exceed 1000 characters")
    private String bio;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    @NotBlank(message = "Phone number is required")
    private String phoneNumber;

    @Size(max = 500, message = "Interests must not exceed 500 characters")
    private String interests;

    private boolean isActive;
}