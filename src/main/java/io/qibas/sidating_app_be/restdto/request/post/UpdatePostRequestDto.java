package io.qibas.sidating_app_be.restdto.request.post;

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
public class UpdatePostRequestDto {
    @NotNull(message = "Post Id required")
    private UUID id;

    // private UUID userProfileId;

    @Size(max = 500, message = "must not exceed 500 characters")
    private String imageUrl;

    @Size(max = 1000, message = "must not exceed 1000 characters")
    private String caption;

    private boolean isActive;
}