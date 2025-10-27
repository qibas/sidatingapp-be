package io.qibas.sidating_app_be.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.UUID;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import io.qibas.sidating_app_be.dto.post.CreatePostDto;
import io.qibas.sidating_app_be.dto.post.ReadPostDto;
import io.qibas.sidating_app_be.dto.post.UpdatePostDto;
import io.qibas.sidating_app_be.model.Post;
import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PostServiceImpl implements PostService {
    
    @Autowired
    private PostRepository postRepository;
    
    @Autowired
    private UserProfileService userProfileService;

    @Override
    public Post createPost(CreatePostDto createPostDto) {
        UserProfile userProfile = userProfileService.getUserProfile(createPostDto.getUserProfileId());
        if (userProfile == null) {
            System.out.println("ERROR: userProfile not found for userProfileId " + createPostDto.getUserProfileId());
            return null;
        }

        Post post = Post.builder()
                .id(UUID.randomUUID())
                .userProfileId(createPostDto.getUserProfileId())
                .userProfile(userProfile)
                .imageUrl(createPostDto.getImageUrl())
                .caption(createPostDto.getCaption())
                .createdAt(LocalDateTime.now())
                .isActive(true)
                .build();

        return postRepository.save(post);
    }

    @Override
    public List<Post> getAllPosts(UUID userProfileId, String sort) {
        if (userProfileId != null) {
            return postRepository.findByUserProfileIdNotDeletedWithSort(userProfileId, sort);
        } else {
            return postRepository.findAllNotDeletedWithSort(sort);
        }
    }

    @Override
    public Post getPost(UUID id) {
        return postRepository.findByIdNotDeleted(id).orElse(null); // Only non-deleted posts
    }

    @Override
    public Post updatePost(UpdatePostDto updatePostDto) {
        Optional<Post> existingPostOpt = postRepository.findByIdNotDeleted(updatePostDto.getId());
        if (existingPostOpt.isEmpty()) {
            return null;
        }

        UserProfile userProfile = userProfileService.getUserProfile(updatePostDto.getUserProfileId());
        if (userProfile == null) {
            return null;
        }

        Post existingPost = existingPostOpt.get();
        existingPost.setUserProfileId(updatePostDto.getUserProfileId());
        existingPost.setUserProfile(userProfile);
        existingPost.setImageUrl(updatePostDto.getImageUrl());
        existingPost.setCaption(updatePostDto.getCaption());
        existingPost.setUpdatedAt(LocalDateTime.now());

        return postRepository.save(existingPost);
    }

    @Override
    public Post deletePost(UUID id) {
        Optional<Post> postOpt = postRepository.findByIdNotDeleted(id);
        if (postOpt.isEmpty()) {
            return null;
        }
        
        Post post = postOpt.get();
        
        post.setDeletedAt(LocalDateTime.now());
        return postRepository.save(post);
    }

    @Override
    public Post likedPost(UUID postId, UUID userProfileId) {
        Post post = getPost(postId);
        if (post == null) {
            return null;
        }

        UserProfile user = userProfileService.getUserProfile(userProfileId);
        if (user == null) {
            return null;
        }

        if (post.getLikes() == null) {
            post.setLikes(new ArrayList<>());
        }

        boolean alreadyLiked = post.getLikes().stream()
                .anyMatch(u -> u.getId().equals(userProfileId));

        if (!alreadyLiked) {
            post.getLikes().add(user);
        } else {
            post.getLikes().removeIf(u -> u.getId().equals(userProfileId));
        }

        return postRepository.save(post);
    }

    @Override
    public List<ReadPostDto> getAllPostsDto(UUID userProfileId, String sort) {
        List<Post> posts;
        if (userProfileId != null) {
            posts = postRepository.findByUserProfileIdNotDeletedWithSort(userProfileId, sort);
        } else {
            posts = postRepository.findAllNotDeletedWithSort(sort);
        }
        
        return posts.stream()
                .map(this::mapToReadPostDto)
                .collect(Collectors.toList());
    }

    @Override
    public ReadPostDto getPostDto(UUID id) {
        Post post = postRepository.findByIdNotDeleted(id).orElse(null);
        if (post == null) {
            return null;
        }
        return mapToReadPostDto(post);
    }

    // Helper method to map Post to ReadPostDto
    private ReadPostDto mapToReadPostDto(Post post) {
        int likeCount = post.getLikes() != null ? post.getLikes().size() : 0;
        String timeAgo = calculateTimeAgo(post.getCreatedAt());
        
        // Pastikan user profile tidak null sebelum mengakses propertinya
        UserProfile userProfile = post.getUserProfile();
        String userProfileName = userProfile != null ? userProfile.getName() : "Unknown User";
        
        List<String> likesUsernames = new ArrayList<>();
        if (post.getLikes() != null) {
            likesUsernames = post.getLikes().stream()
                    .map(user -> user.getNickname() != null ? user.getNickname() : user.getName())
                    .collect(Collectors.toList());
        }

        return ReadPostDto.builder()
                .id(post.getId())
                .userProfileId(post.getUserProfileId())
                .userProfileName(userProfileName)
                .imageUrl(post.getImageUrl())
                .caption(post.getCaption())
                .createdAt(post.getCreatedAt())
                .likes(likesUsernames)
                .likeCount(likeCount)
                .timeAgo(timeAgo)
                .build();
    }

    // Calculate time ago from createdAt
    private String calculateTimeAgo(LocalDateTime createdAt) {
        if (createdAt == null) {
            return "Unknown";
        }

        LocalDateTime now = LocalDateTime.now();
        
        long minutes = ChronoUnit.MINUTES.between(createdAt, now);
        long hours = ChronoUnit.HOURS.between(createdAt, now);
        long days = ChronoUnit.DAYS.between(createdAt, now);
        long weeks = days / 7;
        long months = days / 30;
        long years = days / 365;

        if (minutes < 60) {
            return "Just now";
        } else if (hours < 24) {
            return hours + (hours == 1 ? " hour ago" : " hours ago");
        } else if (days < 7) {
            return days + (days == 1 ? " day ago" : " days ago");
        } else if (weeks < 4) {
            return weeks + (weeks == 1 ? " week ago" : " weeks ago");
        } else if (months < 12) {
            return months + (months == 1 ? " month ago" : " months ago");
        } else {
            return years + (years == 1 ? " year ago" : " years ago");
        }
    }
}
