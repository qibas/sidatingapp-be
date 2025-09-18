package io.qibas.sidating_app_be.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Post {
    private UUID id;
    private UUID userId;       // Relasi ke UserProfile
    private String imageUrl;   // Link gambar
    private String caption;    // Caption tulisan
    private LocalDateTime createdAt;
    private UserProfile userProfile; // Relasi ke UserProfile
    private List<UserProfile> likes;
}
