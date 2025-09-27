package io.qibas.sidating_app_be.service;

import io.qibas.sidating_app_be.dto.post.CreatePostDto;
import io.qibas.sidating_app_be.dto.post.ReadPostDto;
import io.qibas.sidating_app_be.dto.post.UpdatePostDto;
import io.qibas.sidating_app_be.model.Post;
import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.repository.PostRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {
    
    @Mock
    private PostRepository postRepository;
    
    @Mock
    private UserProfileService userProfileService;
    
    @InjectMocks
    private PostServiceImpl postService;
    
    private UserProfile user1, user2;
    private UUID user1Id, user2Id;
    private Post post1, post2;
    private CreatePostDto createPostDto;
    private UpdatePostDto updatePostDto;
    
    @BeforeEach
    void setUp() {
        user1Id = UUID.randomUUID();
        user2Id = UUID.randomUUID();
        
        user1 = UserProfile.builder()
                .id(user1Id)
                .name("John Doe")
                .nickname("johndoe")
                .gender("MALE")
                .birthdate(LocalDate.of(2000, 1, 1))
                .email("john@example.com")
                .phoneNumber("081234567890")
                .isActive(true)
                .build();

        user2 = UserProfile.builder()
                .id(user2Id)
                .name("Jane Smith")
                .nickname("janesmith")
                .gender("FEMALE")
                .birthdate(LocalDate.of(1999, 5, 15))
                .email("jane@example.com")
                .phoneNumber("081234567891")
                .isActive(true)
                .build();

        post1 = Post.builder()
                .id(UUID.randomUUID())
                .userProfileId(user1Id)
                .userProfile(user1)
                .imageUrl("https://example.com/image1.jpg")
                .caption("Hello World!")
                .createdAt(LocalDateTime.now())
                .likes(new ArrayList<>())
                .isActive(true)
                .build();
                
        post2 = Post.builder()
                .id(UUID.randomUUID())
                .userProfileId(user2Id)
                .userProfile(user2)
                .imageUrl("https://example.com/image2.jpg")
                .caption("Beautiful sunset")
                .createdAt(LocalDateTime.now().minusHours(1))
                .likes(new ArrayList<>())
                .isActive(true)
                .build();

        createPostDto = CreatePostDto.builder()
                .userProfileId(user1Id)
                .imageUrl("https://example.com/new-image.jpg")
                .caption("New post caption")
                .build();

        updatePostDto = UpdatePostDto.builder()
                .id(post1.getId())
                .userProfileId(user1Id)
                .imageUrl("https://example.com/updated-image.jpg")
                .caption("Updated caption")
                .build();
    }

    @Test
    void testCreatePostSuccess() {
        when(userProfileService.getUserProfile(user1Id)).thenReturn(user1);
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> {
            Post post = invocation.getArgument(0);
            post.setId(UUID.randomUUID());
            return post;
        });

        Post result = postService.createPost(createPostDto);

        assertNotNull(result);
        assertEquals(createPostDto.getCaption(), result.getCaption());
        assertEquals(createPostDto.getImageUrl(), result.getImageUrl());
        assertEquals(user1Id, result.getUserProfileId());
        assertEquals(user1, result.getUserProfile());
        assertTrue(result.isActive());
        
        verify(userProfileService, times(1)).getUserProfile(user1Id);
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testCreatePostUserNotFound() {
        when(userProfileService.getUserProfile(user1Id)).thenReturn(null);

        Post result = postService.createPost(createPostDto);

        assertNull(result);
        verify(userProfileService, times(1)).getUserProfile(user1Id);
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testGetAllPostsWithoutFilter() {
        List<Post> posts = Arrays.asList(post1, post2);
        when(postRepository.findAllNotDeletedWithSort("desc")).thenReturn(posts);

        List<Post> result = postService.getAllPosts(null, "desc");

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(postRepository, times(1)).findAllNotDeletedWithSort("desc");
        verify(postRepository, never()).findByUserProfileIdNotDeletedWithSort(any(), anyString());
    }

    @Test
    void testGetAllPostsWithUserFilter() {
        List<Post> userPosts = Arrays.asList(post1);
        when(postRepository.findByUserProfileIdNotDeletedWithSort(user1Id, "asc")).thenReturn(userPosts);

        List<Post> result = postService.getAllPosts(user1Id, "asc");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(post1, result.get(0));
        verify(postRepository, times(1)).findByUserProfileIdNotDeletedWithSort(user1Id, "asc");
        verify(postRepository, never()).findAllNotDeletedWithSort(anyString());
    }

    @Test
    void testGetPostFound() {
        when(postRepository.findByIdNotDeleted(post1.getId())).thenReturn(Optional.of(post1));

        Post result = postService.getPost(post1.getId());

        assertNotNull(result);
        assertEquals(post1, result);
        verify(postRepository, times(1)).findByIdNotDeleted(post1.getId());
    }

    @Test
    void testGetPostNotFound() {
        UUID fakeId = UUID.randomUUID();
        when(postRepository.findByIdNotDeleted(fakeId)).thenReturn(Optional.empty());

        Post result = postService.getPost(fakeId);

        assertNull(result);
        verify(postRepository, times(1)).findByIdNotDeleted(fakeId);
    }

    @Test
    void testUpdatePostSuccess() {
        when(postRepository.findByIdNotDeleted(post1.getId())).thenReturn(Optional.of(post1));
        when(userProfileService.getUserProfile(user1Id)).thenReturn(user1);
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post result = postService.updatePost(updatePostDto);

        assertNotNull(result);
        assertEquals(updatePostDto.getCaption(), result.getCaption());
        assertEquals(updatePostDto.getImageUrl(), result.getImageUrl());
        assertNotNull(result.getUpdatedAt());
        
        verify(postRepository, times(1)).findByIdNotDeleted(post1.getId());
        verify(userProfileService, times(1)).getUserProfile(user1Id);
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testUpdatePostNotFound() {
        when(postRepository.findByIdNotDeleted(post1.getId())).thenReturn(Optional.empty());

        Post result = postService.updatePost(updatePostDto);

        assertNull(result);
        verify(postRepository, times(1)).findByIdNotDeleted(post1.getId());
        verify(userProfileService, never()).getUserProfile(any());
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testUpdatePostUserNotFound() {
        when(postRepository.findByIdNotDeleted(post1.getId())).thenReturn(Optional.of(post1));
        when(userProfileService.getUserProfile(user1Id)).thenReturn(null);

        Post result = postService.updatePost(updatePostDto);

        assertNull(result);
        verify(postRepository, times(1)).findByIdNotDeleted(post1.getId());
        verify(userProfileService, times(1)).getUserProfile(user1Id);
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testDeletePostSuccess() {
        when(postRepository.findByIdNotDeleted(post1.getId())).thenReturn(Optional.of(post1));
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> {
            Post post = invocation.getArgument(0);
            post.setDeletedAt(LocalDateTime.now());
            return post;
        });

        Post result = postService.deletePost(post1.getId());

        assertNotNull(result);
        assertNotNull(result.getDeletedAt());
        verify(postRepository, times(1)).findByIdNotDeleted(post1.getId());
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testDeletePostNotFound() {
        UUID fakeId = UUID.randomUUID();
        when(postRepository.findByIdNotDeleted(fakeId)).thenReturn(Optional.empty());

        Post result = postService.deletePost(fakeId);

        assertNull(result);
        verify(postRepository, times(1)).findByIdNotDeleted(fakeId);
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testLikePostSuccess() {
        post1.setLikes(new ArrayList<>());
        when(postRepository.findByIdNotDeleted(post1.getId())).thenReturn(Optional.of(post1));
        when(userProfileService.getUserProfile(user2Id)).thenReturn(user2);
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post result = postService.likedPost(post1.getId(), user2Id);

        assertNotNull(result);
        assertEquals(1, result.getLikes().size());
        assertTrue(result.getLikes().contains(user2));
        
        verify(postRepository, times(1)).findByIdNotDeleted(post1.getId());
        verify(userProfileService, times(1)).getUserProfile(user2Id);
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testUnlikePostSuccess() {
        List<UserProfile> likes = new ArrayList<>();
        likes.add(user2);
        post1.setLikes(likes);
        
        when(postRepository.findByIdNotDeleted(post1.getId())).thenReturn(Optional.of(post1));
        when(userProfileService.getUserProfile(user2Id)).thenReturn(user2);
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Post result = postService.likedPost(post1.getId(), user2Id);

        assertNotNull(result);
        assertEquals(0, result.getLikes().size());
        assertFalse(result.getLikes().contains(user2));
        
        verify(postRepository, times(1)).findByIdNotDeleted(post1.getId());
        verify(userProfileService, times(1)).getUserProfile(user2Id);
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testLikePostNotFound() {
        UUID fakeId = UUID.randomUUID();
        when(postRepository.findByIdNotDeleted(fakeId)).thenReturn(Optional.empty());

        Post result = postService.likedPost(fakeId, user2Id);

        assertNull(result);
        verify(postRepository, times(1)).findByIdNotDeleted(fakeId);
        verify(userProfileService, never()).getUserProfile(any());
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testLikePostUserNotFound() {
        when(postRepository.findByIdNotDeleted(post1.getId())).thenReturn(Optional.of(post1));
        when(userProfileService.getUserProfile(user2Id)).thenReturn(null);

        Post result = postService.likedPost(post1.getId(), user2Id);

        assertNull(result);
        verify(postRepository, times(1)).findByIdNotDeleted(post1.getId());
        verify(userProfileService, times(1)).getUserProfile(user2Id);
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testGetAllPostsDto() {
        List<Post> posts = Arrays.asList(post1, post2);
        when(postRepository.findAllNotDeletedWithSort("desc")).thenReturn(posts);

        List<ReadPostDto> result = postService.getAllPostsDto(null, "desc");

        assertNotNull(result);
        assertEquals(2, result.size());
        
        ReadPostDto dto1 = result.get(0);
        assertEquals(post1.getId(), dto1.getId());
        assertEquals(post1.getCaption(), dto1.getCaption());
        assertEquals(post1.getUserProfile().getName(), dto1.getUserProfileName());
        assertEquals(0, dto1.getLikeCount());
        assertNotNull(dto1.getTimeAgo());
        
        verify(postRepository, times(1)).findAllNotDeletedWithSort("desc");
    }

    @Test
    void testGetPostDto() {
        when(postRepository.findByIdNotDeleted(post1.getId())).thenReturn(Optional.of(post1));

        ReadPostDto result = postService.getPostDto(post1.getId());

        assertNotNull(result);
        assertEquals(post1.getId(), result.getId());
        assertEquals(post1.getCaption(), result.getCaption());
        assertEquals(post1.getUserProfile().getName(), result.getUserProfileName());
        assertEquals(0, result.getLikeCount());
        assertNotNull(result.getTimeAgo());
        
        verify(postRepository, times(1)).findByIdNotDeleted(post1.getId());
    }

    @Test
    void testGetPostDtoNotFound() {
        UUID fakeId = UUID.randomUUID();
        when(postRepository.findByIdNotDeleted(fakeId)).thenReturn(Optional.empty());

        ReadPostDto result = postService.getPostDto(fakeId);

        assertNull(result);
        verify(postRepository, times(1)).findByIdNotDeleted(fakeId);
    }

    @Test
    void testCalculateTimeAgo() {
        // Test with post created 2 hours ago
        Post recentPost = Post.builder()
                .createdAt(LocalDateTime.now().minusHours(2))
                .userProfile(user1)
                .likes(new ArrayList<>())
                .build();

        when(postRepository.findByIdNotDeleted(recentPost.getId())).thenReturn(Optional.of(recentPost));

        ReadPostDto result = postService.getPostDto(recentPost.getId());

        assertNotNull(result);
        assertTrue(result.getTimeAgo().contains("hour"));
    }
}
