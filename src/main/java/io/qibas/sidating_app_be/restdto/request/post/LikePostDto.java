package io.qibas.sidating_app_be.restdto.request.post;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LikePostDto {
    @NotNull(message = "Post Id required")
    private UUID id;
    
    @NotNull(message = "required")
    private UUID userProfileId;
}