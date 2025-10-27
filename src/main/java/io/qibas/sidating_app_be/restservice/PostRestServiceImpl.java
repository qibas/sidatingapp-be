package io.qibas.sidating_app_be.restservice;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.repository.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import io.qibas.sidating_app_be.model.Post;
import io.qibas.sidating_app_be.repository.PostRepository;
import io.qibas.sidating_app_be.restdto.response.post.*;
import io.qibas.sidating_app_be.restdto.request.post.DeletePostDto;
import io.qibas.sidating_app_be.restdto.request.post.CreatePostRequestDto;
import io.qibas.sidating_app_be.restdto.request.post.UpdatePostRequestDto;
import io.qibas.sidating_app_be.restdto.request.post.LikePostDto;

@Service
public class PostRestServiceImpl implements PostRestService {
    
    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Override
    public List<PostResponseDTO> getAllPosts() {
        // Use repository method that excludes deleted posts
        List<Post> posts = postRepository.findAllNotDeleted();
        return posts.stream()
                .map(this::mapToPostResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PostResponseDTO> getPostByUserId(UUID userId) {
        // Use repository method that excludes deleted posts
        List<Post> posts = postRepository.findByUserProfileId(userId);
        return posts.stream()
                .map(this::mapToPostResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PostResponseDTO> getPostByDate(String dateString) {
        LocalDate date = LocalDate.parse(dateString, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59, 999_999_999);

        List<Post> posts = postRepository.findByCreatedAtBetween(startOfDay, endOfDay);
        return posts.stream()
                .map(this::mapToPostResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PostResponseDTO> getPostByUserIdAndDate(UUID userId, String dateString) {
        LocalDate date = LocalDate.parse(dateString, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59, 999_999_999);

        List<Post> posts = postRepository.findByUserProfileIdAndCreatedAtBetween(userId, startOfDay, endOfDay);
        return posts.stream()
                .map(this::mapToPostResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public PostResponseDTO getPostById(UUID id) {
        // Use repository method that excludes deleted posts
        Post post = postRepository.findByIdNotDeleted(id).orElse(null);
        if (post == null) {
            return null;
        }
        return mapToPostResponseDTO(post);
    }

    @Override
    public PostResponseDTO deletePost(DeletePostDto deletePostDto) {
        try {
            System.out.println("=== DELETE POST SERVICE ===");
            System.out.println("Post ID to delete: " + deletePostDto.getId());
            
            // Check if post exists and is not deleted
            Post post = postRepository.findByIdNotDeleted(deletePostDto.getId()).orElse(null);
            if (post == null) {
                System.out.println("Post not found or already deleted for ID: " + deletePostDto.getId());
                return null; // Post not found
            }
            
            System.out.println("Found post to delete: " + post.getCaption());
            
            // Keep a copy for response before deletion
            PostResponseDTO responseDTO = mapToPostResponseDTO(post);
            
            // Soft delete - set isActive to false
            post.setIsActive(false);
            post.setDeletedAt(LocalDateTime.now()); // Set deleted timestamp
            Post savedPost = postRepository.save(post);
            
            System.out.println("Post soft deleted successfully. IsActive: " + savedPost.getIsActive() + ", DeletedAt: " + savedPost.getDeletedAt());
            
            return responseDTO;
        } catch (Exception e) {
            System.err.println("Error deleting post: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public PostResponseDTO createPost(CreatePostRequestDto createPostRequestDto) {
        try {
            // Validate user exists
            UserProfile userProfile = userProfileRepository.findById(createPostRequestDto.getUserProfileId()).orElse(null);
            if (userProfile == null) {
                return null; // User not found
            }

            // Create new post
            Post post = Post.builder()
                    .id(UUID.randomUUID())
                    .userProfileId(createPostRequestDto.getUserProfileId())
                    .imageUrl(createPostRequestDto.getImageUrl())
                    .caption(createPostRequestDto.getCaption())
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .isActive(true)
                    .likes(new ArrayList<>())
                    .build();

            // Save to database
            Post savedPost = postRepository.save(post);
            
            // Return response
            return mapToPostResponseDTO(savedPost);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public PostResponseDTO updatePost(UpdatePostRequestDto updatePostRequestDto) {
        try {
            // Check if post exists
            Post existingPost = postRepository.findById(updatePostRequestDto.getId()).orElse(null);
            if (existingPost == null) {
                return null; // Post not found
            }

            // Update fields only if provided
            if (updatePostRequestDto.getUserProfileId() != null) {
                UserProfile userProfile = userProfileRepository.findById(updatePostRequestDto.getUserProfileId()).orElse(null);
                if (userProfile == null) {
                    return null; // User not found
                }
                existingPost.setUserProfileId(updatePostRequestDto.getUserProfileId());
            }

            if (updatePostRequestDto.getImageUrl() != null) {
                existingPost.setImageUrl(updatePostRequestDto.getImageUrl());
            }

            if (updatePostRequestDto.getCaption() != null) {
                existingPost.setCaption(updatePostRequestDto.getCaption());
            }

            if (updatePostRequestDto.getIsActive() != null) {
                existingPost.setIsActive(updatePostRequestDto.getIsActive());
            }

            existingPost.setUpdatedAt(LocalDateTime.now());

            // Save to database
            Post updatedPost = postRepository.save(existingPost);
            
            // Return response
            return mapToPostResponseDTO(updatedPost);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public PostResponseDTO likePost(LikePostDto likePostDto) {
        try {
            // Check if post exists
            Post post = postRepository.findById(likePostDto.getId()).orElse(null);
            if (post == null) {
                return null; // Post not found
            }

            // Check if user exists
            UserProfile userProfile = userProfileRepository.findById(likePostDto.getUserProfileId()).orElse(null);
            if (userProfile == null) {
                return null; // User not found
            }

            // Initialize likes list if null
            if (post.getLikes() == null) {
                post.setLikes(new ArrayList<>());
            }

            // Check if user already liked this post
            boolean alreadyLiked = post.getLikes().stream()
                    .anyMatch(u -> u.getId().equals(likePostDto.getUserProfileId()));

            // Toggle like status
            if (alreadyLiked) {
                // Unlike the post
                post.getLikes().removeIf(u -> u.getId().equals(likePostDto.getUserProfileId()));
            } else {
                // Like the post
                post.getLikes().add(userProfile);
            }

            // Update post
            post.setUpdatedAt(LocalDateTime.now());
            Post updatedPost = postRepository.save(post);
            
            // Return response
            return mapToPostResponseDTO(updatedPost);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private PostResponseDTO mapToPostResponseDTO(Post post) {
        String userProfileName = "Unknown User";
        if (post.getUserProfile() != null) {
            userProfileName = post.getUserProfile().getName();
        }

        String timeAgo = "Unknown time";
        if (post.getCreatedAt() != null) {
            LocalDateTime now = LocalDateTime.now();
            long hours = ChronoUnit.HOURS.between(post.getCreatedAt(), now);
            long days = ChronoUnit.DAYS.between(post.getCreatedAt(), now);
            long weeks = days / 7;
            long months = days / 30;
            long years = days / 365;

            if (hours < 1) {
                timeAgo = "Just Now";
            } else if (hours < 24) {
                timeAgo = hours + " hour" + (hours > 1 ? "s" : "") + " ago";
            } else if (days < 7) {
                timeAgo = days + " day" + (days > 1 ? "s" : "") + " ago";
            } else if (weeks < 4) {
                timeAgo = weeks + " week" + (weeks > 1 ? "s" : "") + " ago";
            } else if (months < 12) {
                timeAgo = months + " month" + (months > 1 ? "s" : "") + " ago";
            } else {
                timeAgo = years + " year" + (years > 1 ? "s" : "") + " ago";
            }
        }

        List<String> likes = new ArrayList<>();
        if (post.getLikes() != null) {
            for (UserProfile user : post.getLikes()) {
                likes.add(user.getNickname());
            }
        }

        return PostResponseDTO.builder()
                .id(post.getId())
                .userProfileId(post.getUserProfileId())
                .userProfileName(userProfileName)
                .imageUrl(post.getImageUrl())
                .caption(post.getCaption())
                .createdAt(post.getCreatedAt())
                .likes(likes)
                .likeCount(likes.size())
                .timeAgo(timeAgo)
                .build();
    }
}