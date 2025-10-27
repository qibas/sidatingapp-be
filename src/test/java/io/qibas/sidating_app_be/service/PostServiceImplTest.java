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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceImplTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserProfileService userProfileService;

    @InjectMocks
    private PostServiceImpl postService;

    private Post post;
    private UserProfile userProfile;
    private CreatePostDto createPostDto;
    private UpdatePostDto updatePostDto;
    private UUID postId;
    private UUID userProfileId;

    @BeforeEach
    void setUp() {
        postId = UUID.randomUUID();
        userProfileId = UUID.randomUUID();

        userProfile = UserProfile.builder()
                .id(userProfileId)
                .name("Test User")
                .nickname("testuser")
                .birthdate(LocalDate.of(1995, 5, 15))
                .email("test@example.com")
                .isActive(true)
                .build();

        post = Post.builder()
                .id(postId)
                .userProfileId(userProfileId)
                .userProfile(userProfile)
                .imageUrl("https://example.com/image.jpg")
                .caption("Test Caption")
                .createdAt(LocalDateTime.now())
                .isActive(true)
                .likes(new ArrayList<>())
                .build();

        createPostDto = CreatePostDto.builder()
                .userProfileId(userProfileId)
                .imageUrl("https://example.com/image.jpg")
                .caption("Test Caption")
                .build();

        updatePostDto = UpdatePostDto.builder()
                .id(postId)
                .userProfileId(userProfileId)
                .imageUrl("https://example.com/updated.jpg")
                .caption("Updated Caption")
                .build();
    }

    @Test
    void testCreatePostSuccess() {
        when(userProfileService.getUserProfile(userProfileId)).thenReturn(userProfile);
        when(postRepository.save(any(Post.class))).thenReturn(post);

        Post result = postService.createPost(createPostDto);

        assertNotNull(result);
        assertEquals("Test Caption", result.getCaption());
        verify(userProfileService, times(1)).getUserProfile(userProfileId);
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testCreatePostUserNotFound() {
        when(userProfileService.getUserProfile(userProfileId)).thenReturn(null);

        Post result = postService.createPost(createPostDto);

        assertNull(result);
        verify(userProfileService, times(1)).getUserProfile(userProfileId);
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testGetAllPostsWithUserProfileId() {
        List<Post> posts = Arrays.asList(post);
        when(postRepository.findByUserProfileIdNotDeletedWithSort(userProfileId, "newest"))
                .thenReturn(posts);

        List<Post> result = postService.getAllPosts(userProfileId, "newest");

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(postRepository, times(1)).findByUserProfileIdNotDeletedWithSort(userProfileId, "newest");
    }

    @Test
    void testGetAllPostsWithoutUserProfileId() {
        List<Post> posts = Arrays.asList(post);
        when(postRepository.findAllNotDeletedWithSort("newest")).thenReturn(posts);

        List<Post> result = postService.getAllPosts(null, "newest");

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(postRepository, times(1)).findAllNotDeletedWithSort("newest");
    }

    @Test
    void testGetPost() {
        when(postRepository.findByIdNotDeleted(postId)).thenReturn(Optional.of(post));

        Post result = postService.getPost(postId);

        assertNotNull(result);
        assertEquals(postId, result.getId());
        verify(postRepository, times(1)).findByIdNotDeleted(postId);
    }

    @Test
    void testGetPostNotFound() {
        when(postRepository.findByIdNotDeleted(postId)).thenReturn(Optional.empty());

        Post result = postService.getPost(postId);

        assertNull(result);
        verify(postRepository, times(1)).findByIdNotDeleted(postId);
    }

    @Test
    void testUpdatePostSuccess() {
        when(postRepository.findByIdNotDeleted(postId)).thenReturn(Optional.of(post));
        when(userProfileService.getUserProfile(userProfileId)).thenReturn(userProfile);
        when(postRepository.save(any(Post.class))).thenReturn(post);

        Post result = postService.updatePost(updatePostDto);

        assertNotNull(result);
        verify(postRepository, times(1)).findByIdNotDeleted(postId);
        verify(userProfileService, times(1)).getUserProfile(userProfileId);
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testUpdatePostNotFound() {
        when(postRepository.findByIdNotDeleted(postId)).thenReturn(Optional.empty());

        Post result = postService.updatePost(updatePostDto);

        assertNull(result);
        verify(postRepository, times(1)).findByIdNotDeleted(postId);
        verify(userProfileService, never()).getUserProfile(any());
    }

    @Test
    void testUpdatePostUserNotFound() {
        when(postRepository.findByIdNotDeleted(postId)).thenReturn(Optional.of(post));
        when(userProfileService.getUserProfile(userProfileId)).thenReturn(null);

        Post result = postService.updatePost(updatePostDto);

        assertNull(result);
        verify(postRepository, times(1)).findByIdNotDeleted(postId);
        verify(userProfileService, times(1)).getUserProfile(userProfileId);
    }

    @Test
    void testDeletePostSuccess() {
        when(postRepository.findByIdNotDeleted(postId)).thenReturn(Optional.of(post));
        when(postRepository.save(any(Post.class))).thenReturn(post);

        Post result = postService.deletePost(postId);

        assertNotNull(result);
        assertNotNull(result.getDeletedAt());
        verify(postRepository, times(1)).findByIdNotDeleted(postId);
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testDeletePostNotFound() {
        when(postRepository.findByIdNotDeleted(postId)).thenReturn(Optional.empty());

        Post result = postService.deletePost(postId);

        assertNull(result);
        verify(postRepository, times(1)).findByIdNotDeleted(postId);
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testLikedPostAddLike() {
        when(postRepository.findByIdNotDeleted(postId)).thenReturn(Optional.of(post));
        when(userProfileService.getUserProfile(userProfileId)).thenReturn(userProfile);
        when(postRepository.save(any(Post.class))).thenReturn(post);

        Post result = postService.likedPost(postId, userProfileId);

        assertNotNull(result);
        verify(postRepository, times(1)).findByIdNotDeleted(postId);
        verify(userProfileService, times(1)).getUserProfile(userProfileId);
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testLikedPostRemoveLike() {
        post.getLikes().add(userProfile);
        when(postRepository.findByIdNotDeleted(postId)).thenReturn(Optional.of(post));
        when(userProfileService.getUserProfile(userProfileId)).thenReturn(userProfile);
        when(postRepository.save(any(Post.class))).thenReturn(post);

        Post result = postService.likedPost(postId, userProfileId);

        assertNotNull(result);
        verify(postRepository, times(1)).findByIdNotDeleted(postId);
        verify(userProfileService, times(1)).getUserProfile(userProfileId);
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testLikedPostPostNotFound() {
        when(postRepository.findByIdNotDeleted(postId)).thenReturn(Optional.empty());

        Post result = postService.likedPost(postId, userProfileId);

        assertNull(result);
        verify(postRepository, times(1)).findByIdNotDeleted(postId);
    }

    @Test
    void testLikedPostUserNotFound() {
        when(postRepository.findByIdNotDeleted(postId)).thenReturn(Optional.of(post));
        when(userProfileService.getUserProfile(userProfileId)).thenReturn(null);

        Post result = postService.likedPost(postId, userProfileId);

        assertNull(result);
        verify(postRepository, times(1)).findByIdNotDeleted(postId);
        verify(userProfileService, times(1)).getUserProfile(userProfileId);
    }

    @Test
    void testGetAllPostsDto() {
        List<Post> posts = Arrays.asList(post);
        when(postRepository.findByUserProfileIdNotDeletedWithSort(userProfileId, "newest"))
                .thenReturn(posts);

        List<ReadPostDto> result = postService.getAllPostsDto(userProfileId, "newest");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test User", result.get(0).getUserProfileName());
        verify(postRepository, times(1)).findByUserProfileIdNotDeletedWithSort(userProfileId, "newest");
    }

    @Test
    void testGetAllPostsDtoWithoutUserId() {
        List<Post> posts = Arrays.asList(post);
        when(postRepository.findAllNotDeletedWithSort("newest")).thenReturn(posts);

        List<ReadPostDto> result = postService.getAllPostsDto(null, "newest");

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(postRepository, times(1)).findAllNotDeletedWithSort("newest");
    }

    @Test
    void testGetPostDto() {
        when(postRepository.findByIdNotDeleted(postId)).thenReturn(Optional.of(post));

        ReadPostDto result = postService.getPostDto(postId);

        assertNotNull(result);
        assertEquals("Test User", result.getUserProfileName());
        verify(postRepository, times(1)).findByIdNotDeleted(postId);
    }

    @Test
    void testGetPostDtoNotFound() {
        when(postRepository.findByIdNotDeleted(postId)).thenReturn(Optional.empty());

        ReadPostDto result = postService.getPostDto(postId);

        assertNull(result);
        verify(postRepository, times(1)).findByIdNotDeleted(postId);
    }

    @Test
    void testMapToReadPostDtoWithNullUserProfile() {
        post.setUserProfile(null);
        when(postRepository.findByIdNotDeleted(postId)).thenReturn(Optional.of(post));

        ReadPostDto result = postService.getPostDto(postId);

        assertNotNull(result);
        assertEquals("Unknown User", result.getUserProfileName());
    }

    @Test
    void testCalculateTimeAgoWithNullCreatedAt() {
        post.setCreatedAt(null);
        when(postRepository.findByIdNotDeleted(postId)).thenReturn(Optional.of(post));

        ReadPostDto result = postService.getPostDto(postId);

        assertNotNull(result);
        assertEquals("Unknown", result.getTimeAgo());
    }
}