package io.qibas.sidating_app_be.restdto.request.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePostRequestDto {
    // @NotNull(message = "required")
    // private UUID userProfileId;

    @NotBlank(message = "required")
    @Size(max = 500, message = "must not exceed 500 characters")
    private String imageUrl;

    @NotBlank(message = "required") 
    @Size(max = 1000, message = "must not exceed 1000 characters")
    private String caption;
}