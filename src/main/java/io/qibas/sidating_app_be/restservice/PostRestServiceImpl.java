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
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


import io.qibas.sidating_app_be.model.Post;
import io.qibas.sidating_app_be.repository.PostRepository;
import io.qibas.sidating_app_be.restdto.response.post.*;
import io.qibas.sidating_app_be.security.jwt.JwtUtils;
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

    @Autowired
    private JwtUtils jwtUtils;

    private UserProfile getAuthenticatedUser() {
        String currentUsername = jwtUtils.getCurrentUsername();
        UserProfile authUser = userProfileRepository.findByUsername(currentUsername);
        if (authUser == null) {
            throw new UsernameNotFoundException("Authenticated user not found.");
        }
        return authUser;
    }

    private boolean isAdmin(UserProfile user) {
        return user.getRole() != null && "Admin".equalsIgnoreCase(user.getRole().getRoleName());
    }

    private boolean isPostOwner(Post post, UserProfile user) {
        return post.getUserProfileId().equals(user.getId());
    }

    @Override
    public List<PostResponseDTO> getAllPosts() {
        List<Post> posts = postRepository.findAll();
        return posts.stream()
                .map(this::mapToPostResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PostResponseDTO> getPostByUserId(UUID userId) {
        UserProfile user = getAuthenticatedUser();

        if (!isAdmin(user)) {
            throw new SecurityException("You are not authorized to filter posts by user ID.");
        }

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
        UserProfile user = getAuthenticatedUser();

        if (!isAdmin(user)) {
            throw new SecurityException("You are not authorized to filter posts by user ID.");
        }

        LocalDate date = LocalDate.parse(dateString, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59, 999_999_999);

        List<Post> posts = postRepository.findByUserProfileIdAndCreatedAtBetween(userId, startOfDay, endOfDay);
        return posts.stream()
                .map(this::mapToPostResponseDTO)
                .collect(Collectors.toList());
    }


    private PostResponseDTO mapToPostResponseDTO(Post post) {
        if (post == null) {
            return null;
        }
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

    @Override
    public PostResponseDTO getPostById(UUID id) {
        Post post = postRepository.findById(id).orElse(null);
        if (post == null) {
            return null;
        }
        return mapToPostResponseDTO(post);
    }

    @Override
    public PostResponseDTO createPost(CreatePostRequestDto createPostRequestDTO) {
        UserProfile authUser = getAuthenticatedUser();

        Post post = Post.builder()
                .id(UUID.randomUUID())
                .userProfile(authUser)
                .userProfileId(authUser.getId())
                .imageUrl(createPostRequestDTO.getImageUrl())
                .caption(createPostRequestDTO.getCaption())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .isActive(true)
                .likes(new ArrayList<>())
                .build();

        Post savedPost = postRepository.save(post);
        return mapToPostResponseDTO(savedPost);
    }

    @Override
    public PostResponseDTO updatePost(UpdatePostRequestDto updatePostRequestDTO) {
        UserProfile authUser = getAuthenticatedUser();

        Post post = postRepository.findById(updatePostRequestDTO.getId()).orElse(null);
        if (post == null) {
            return null;
        }

        if (!isAdmin(authUser) && !isPostOwner(post, authUser)) {
            throw new SecurityException("You are not authorized to update posts.");
        }

        UserProfile userProfile = userProfileRepository.findById(post.getUserProfileId()).orElse(null);
        if (userProfile == null) {
            throw new IllegalArgumentException("Failed to update post: User with ID " + post.getUserProfileId() + " not found");
        }

        UUID userProfileId = post.getUserProfile().getId();

        post = post.toBuilder()
                .id(updatePostRequestDTO.getId())
                .userProfileId(userProfileId)
                .userProfile(userProfile)
                .imageUrl(updatePostRequestDTO.getImageUrl())
                .caption(updatePostRequestDTO.getCaption())
                .isActive(updatePostRequestDTO.isActive())
                .updatedAt(LocalDateTime.now())
                .likes(post.getLikes())
                .createdAt(post.getCreatedAt())
                .deletedAt(post.getDeletedAt())
                .build();

        Post updatedPost = postRepository.save(post);
        return mapToPostResponseDTO(updatedPost);
    }

    @Override
    public void deletePost(DeletePostDto deletePostRequestDTO) {
        Post post = postRepository.findById(deletePostRequestDTO.getId()).orElse(null);
        if (post == null) {
            return;
        }

        UserProfile authUser = getAuthenticatedUser();

        if (!isAdmin(authUser) && !isPostOwner(post, authUser)) {
            throw new SecurityException("You are not authorized to delete posts.");
        }

        if (post != null) {
            postRepository.delete(post);
        }
    }

    @Override
    public void likePost(LikePostDto likePostRequestDTO) {
        Post post = postRepository.findById(likePostRequestDTO.getId()).orElse(null);
        if (post == null) return;

        UserProfile user = getAuthenticatedUser();

        if (post.getLikes() == null) {
            post.setLikes(new ArrayList<>());
        }

        boolean userHasLiked = post.getLikes().stream()
        .anyMatch(u -> u.getId().equals(user.getId()));
    
        if (userHasLiked) {
            post.getLikes().removeIf(u -> u.getId().equals(user.getId()));
        } else {
            post.getLikes().add(user);
        }
        
        postRepository.save(post);
    }

    @Override
    public List<PostResponseDTO> getPostBySorting(String sortBy) {

        List<Post> posts = postRepository.findAll();

        if (sortBy.equals("newest")) {
            posts = posts.stream()
                    .sorted((p1, p2) -> p2.getCreatedAt().compareTo(p1.getCreatedAt()))
                    .collect(Collectors.toList());
        } else if (sortBy.equals("latest")) {
            posts = posts.stream()
                    .sorted((p1, p2) -> p1.getCreatedAt().compareTo(p2.getCreatedAt()))
                    .collect(Collectors.toList());
        }

        return posts.stream()
                .map(this::mapToPostResponseDTO)
                .collect(Collectors.toList());
    }
}