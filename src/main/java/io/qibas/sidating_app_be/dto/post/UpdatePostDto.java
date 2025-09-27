package io.qibas.sidating_app_be.dto.post;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdatePostDto {
    
    @NotNull(message = "Post ID is required")
    private UUID id;
    
    @NotNull(message = "User Profile ID is required")
    private UUID userProfileId;
    
    @NotEmpty(message = "Image URL is required")
    @Pattern(regexp = "^https?://.*\\.(jpg|jpeg|png|gif|webp)$", 
             message = "Image URL must be a valid HTTP/HTTPS URL ending with jpg, jpeg, png, gif, or webp")
    @Size(max = 500, message = "Image URL must not exceed 500 characters")
    private String imageUrl;
    
    @NotEmpty(message = "Caption is required")
    @Size(min = 1, max = 1000, message = "Caption must be between 1 and 1000 characters")
    private String caption;
}