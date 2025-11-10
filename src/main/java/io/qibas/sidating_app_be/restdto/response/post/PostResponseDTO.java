package io.qibas.sidating_app_be.restdto.response.post;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

import java.util.List;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PostResponseDTO {
    private UUID id;
    private UUID userProfileId;
    private String userProfileName;
    private String caption;
    private String imageUrl;
    private LocalDateTime createdAt;
    // private LocalDateTime updatedAt;

    private List<String> likes;
    private Integer likeCount;
    private String timeAgo;

    //  private boolean isActive;
}   
