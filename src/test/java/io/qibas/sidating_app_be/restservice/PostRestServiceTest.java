package io.qibas.sidating_app_be.restservice;

import io.qibas.sidating_app_be.model.Post;
import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.repository.PostRepository;
import io.qibas.sidating_app_be.repository.UserProfileRepository;
import io.qibas.sidating_app_be.restdto.request.post.CreatePostRequestDto;
import io.qibas.sidating_app_be.restdto.request.post.DeletePostDto;
import io.qibas.sidating_app_be.restdto.request.post.LikePostDto;
import io.qibas.sidating_app_be.restdto.request.post.UpdatePostRequestDto;
import io.qibas.sidating_app_be.restdto.response.post.PostResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostRestServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserProfileRepository userProfileRepository;

    @InjectMocks
    private PostRestServiceImpl postRestService;

    private UUID testUserId;
    private UUID testPostId;
    private UserProfile testUser;
    private Post testPost;

    @BeforeEach
    void setUp() {
        testUserId = UUID.randomUUID();
        testPostId = UUID.randomUUID();

        testUser = UserProfile.builder()
                .id(testUserId)
                .name("Test User")
                .nickname("testuser")
                .email("test@example.com")
                .build();

        testPost = Post.builder()
                .id(testPostId)
                .userProfileId(testUserId)
                .imageUrl("http://example.com/image.jpg")
                .caption("Test Caption")
                .createdAt(LocalDateTime.now().minusHours(2))
                .updatedAt(LocalDateTime.now())
                .isActive(true)
                .likes(new ArrayList<>())
                .userProfile(testUser)
                .build();
    }

    @Test
    void testGetAllPosts_Success() {
        List<Post> posts = List.of(testPost);
        when(postRepository.findAll()).thenReturn(posts);

        List<PostResponseDTO> result = postRestService.getAllPosts();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testPostId, result.get(0).getId());
        verify(postRepository, times(1)).findAll();
    }

    @Test
    void testGetAllPosts_EmptyList() {
        when(postRepository.findAll()).thenReturn(new ArrayList<>());

        List<PostResponseDTO> result = postRestService.getAllPosts();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetPostByUserId_Success() {
        List<Post> posts = List.of(testPost);
        when(postRepository.findByUserProfileId(testUserId)).thenReturn(posts);

        List<PostResponseDTO> result = postRestService.getPostByUserId(testUserId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testUserId, result.get(0).getUserProfileId());
        verify(postRepository, times(1)).findByUserProfileId(testUserId);
    }

    @Test
    void testGetPostByDate_Success() {
        String dateString = "2024-01-15";
        LocalDate date = LocalDate.parse(dateString);
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59, 999_999_999);

        List<Post> posts = List.of(testPost);
        when(postRepository.findByCreatedAtBetween(startOfDay, endOfDay)).thenReturn(posts);

        List<PostResponseDTO> result = postRestService.getPostByDate(dateString);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(postRepository, times(1)).findByCreatedAtBetween(startOfDay, endOfDay);
    }

    @Test
    void testGetPostByUserIdAndDate_Success() {
        String dateString = "2024-01-15";
        LocalDate date = LocalDate.parse(dateString);
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59, 999_999_999);

        List<Post> posts = List.of(testPost);
        when(postRepository.findByUserProfileIdAndCreatedAtBetween(testUserId, startOfDay, endOfDay))
                .thenReturn(posts);

        List<PostResponseDTO> result = postRestService.getPostByUserIdAndDate(testUserId, dateString);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(postRepository, times(1))
                .findByUserProfileIdAndCreatedAtBetween(testUserId, startOfDay, endOfDay);
    }

    @Test
    void testGetPostById_Success() {
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));

        PostResponseDTO result = postRestService.getPostById(testPostId);

        assertNotNull(result);
        assertEquals(testPostId, result.getId());
        assertEquals("Test User", result.getUserProfileName());
        verify(postRepository, times(1)).findById(testPostId);
    }

    @Test
    void testGetPostById_NotFound() {
        when(postRepository.findById(testPostId)).thenReturn(Optional.empty());

        PostResponseDTO result = postRestService.getPostById(testPostId);

        assertNull(result);
        verify(postRepository, times(1)).findById(testPostId);
    }

    @Test
    void testDeletePost_Success() {
        DeletePostDto deleteDto = new DeletePostDto();
        deleteDto.setId(testPostId);

        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));
        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        PostResponseDTO result = postRestService.deletePost(deleteDto);

        assertNotNull(result);
        assertEquals(testPostId, result.getId());
        verify(postRepository, times(1)).findById(testPostId);
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testDeletePost_NotFound() {
        DeletePostDto deleteDto = new DeletePostDto();
        deleteDto.setId(testPostId);

        when(postRepository.findById(testPostId)).thenReturn(Optional.empty());

        PostResponseDTO result = postRestService.deletePost(deleteDto);

        assertNull(result);
        verify(postRepository, times(1)).findById(testPostId);
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testDeletePost_Exception() {
        DeletePostDto deleteDto = new DeletePostDto();
        deleteDto.setId(testPostId);

        when(postRepository.findById(testPostId)).thenThrow(new RuntimeException("Database error"));

        PostResponseDTO result = postRestService.deletePost(deleteDto);

        assertNull(result);
    }

    @Test
    void testCreatePost_Success() {
        CreatePostRequestDto createDto = new CreatePostRequestDto();
        createDto.setUserProfileId(testUserId);
        createDto.setImageUrl("http://example.com/new.jpg");
        createDto.setCaption("New Caption");

        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        PostResponseDTO result = postRestService.createPost(createDto);

        assertNotNull(result);
        verify(userProfileRepository, times(1)).findById(testUserId);
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testCreatePost_UserNotFound() {
        CreatePostRequestDto createDto = new CreatePostRequestDto();
        createDto.setUserProfileId(testUserId);
        createDto.setImageUrl("http://example.com/new.jpg");
        createDto.setCaption("New Caption");

        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.empty());

        PostResponseDTO result = postRestService.createPost(createDto);

        assertNull(result);
        verify(userProfileRepository, times(1)).findById(testUserId);
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testCreatePost_Exception() {
        CreatePostRequestDto createDto = new CreatePostRequestDto();
        createDto.setUserProfileId(testUserId);

        when(userProfileRepository.findById(testUserId)).thenThrow(new RuntimeException("Database error"));

        PostResponseDTO result = postRestService.createPost(createDto);

        assertNull(result);
    }

    @Test
    void testUpdatePost_Success() {
        UpdatePostRequestDto updateDto = new UpdatePostRequestDto();
        updateDto.setId(testPostId);
        updateDto.setCaption("Updated Caption");
        updateDto.setImageUrl("http://example.com/updated.jpg");

        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));
        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        PostResponseDTO result = postRestService.updatePost(updateDto);

        assertNotNull(result);
        verify(postRepository, times(1)).findById(testPostId);
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testUpdatePost_WithUserProfileId() {
        UpdatePostRequestDto updateDto = new UpdatePostRequestDto();
        updateDto.setId(testPostId);
        updateDto.setUserProfileId(testUserId);

        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        PostResponseDTO result = postRestService.updatePost(updateDto);

        assertNotNull(result);
        verify(userProfileRepository, times(1)).findById(testUserId);
    }

    @Test
    void testUpdatePost_WithIsActive() {
        UpdatePostRequestDto updateDto = new UpdatePostRequestDto();
        updateDto.setId(testPostId);
        updateDto.setIsActive(false);

        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));
        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        PostResponseDTO result = postRestService.updatePost(updateDto);

        assertNotNull(result);
    }

    @Test
    void testUpdatePost_UserNotFound() {
        UpdatePostRequestDto updateDto = new UpdatePostRequestDto();
        updateDto.setId(testPostId);
        updateDto.setUserProfileId(testUserId);

        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.empty());

        PostResponseDTO result = postRestService.updatePost(updateDto);

        assertNull(result);
    }

    @Test
    void testUpdatePost_PostNotFound() {
        UpdatePostRequestDto updateDto = new UpdatePostRequestDto();
        updateDto.setId(testPostId);

        when(postRepository.findById(testPostId)).thenReturn(Optional.empty());

        PostResponseDTO result = postRestService.updatePost(updateDto);

        assertNull(result);
    }

    @Test
    void testUpdatePost_Exception() {
        UpdatePostRequestDto updateDto = new UpdatePostRequestDto();
        updateDto.setId(testPostId);

        when(postRepository.findById(testPostId)).thenThrow(new RuntimeException("Database error"));

        PostResponseDTO result = postRestService.updatePost(updateDto);

        assertNull(result);
    }

    @Test
    void testLikePost_Success() {
        LikePostDto likeDto = new LikePostDto();
        likeDto.setId(testPostId);
        likeDto.setUserProfileId(testUserId);

        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        PostResponseDTO result = postRestService.likePost(likeDto);

        assertNotNull(result);
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testLikePost_Unlike() {
        testPost.getLikes().add(testUser);

        LikePostDto likeDto = new LikePostDto();
        likeDto.setId(testPostId);
        likeDto.setUserProfileId(testUserId);

        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        PostResponseDTO result = postRestService.likePost(likeDto);

        assertNotNull(result);
        verify(postRepository, times(1)).save(any(Post.class));
    }

    @Test
    void testLikePost_NullLikesList() {
        testPost.setLikes(null);

        LikePostDto likeDto = new LikePostDto();
        likeDto.setId(testPostId);
        likeDto.setUserProfileId(testUserId);

        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        PostResponseDTO result = postRestService.likePost(likeDto);

        assertNotNull(result);
    }

    @Test
    void testLikePost_PostNotFound() {
        LikePostDto likeDto = new LikePostDto();
        likeDto.setId(testPostId);
        likeDto.setUserProfileId(testUserId);

        when(postRepository.findById(testPostId)).thenReturn(Optional.empty());

        PostResponseDTO result = postRestService.likePost(likeDto);

        assertNull(result);
    }

    @Test
    void testLikePost_UserNotFound() {
        LikePostDto likeDto = new LikePostDto();
        likeDto.setId(testPostId);
        likeDto.setUserProfileId(testUserId);

        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.empty());

        PostResponseDTO result = postRestService.likePost(likeDto);

        assertNull(result);
    }

    @Test
    void testLikePost_Exception() {
        LikePostDto likeDto = new LikePostDto();
        likeDto.setId(testPostId);
        likeDto.setUserProfileId(testUserId);

        when(postRepository.findById(testPostId)).thenThrow(new RuntimeException("Database error"));

        PostResponseDTO result = postRestService.likePost(likeDto);

        assertNull(result);
    }

    @Test
    void testMapToPostResponseDTO_WithNullUserProfile() {
        testPost.setUserProfile(null);
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));

        PostResponseDTO result = postRestService.getPostById(testPostId);

        assertNotNull(result);
        assertEquals("Unknown User", result.getUserProfileName());
    }

    @Test
    void testMapToPostResponseDTO_WithNullCreatedAt() {
        testPost.setCreatedAt(null);
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));

        PostResponseDTO result = postRestService.getPostById(testPostId);

        assertNotNull(result);
        assertEquals("Unknown time", result.getTimeAgo());
    }

    @Test
    void testMapToPostResponseDTO_TimeAgo_JustNow() {
        testPost.setCreatedAt(LocalDateTime.now().minusMinutes(30));
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));

        PostResponseDTO result = postRestService.getPostById(testPostId);

        assertEquals("Just Now", result.getTimeAgo());
    }

    @Test
    void testMapToPostResponseDTO_TimeAgo_Hours() {
        testPost.setCreatedAt(LocalDateTime.now().minusHours(5));
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));

        PostResponseDTO result = postRestService.getPostById(testPostId);

        assertTrue(result.getTimeAgo().contains("hour"));
    }

    @Test
    void testMapToPostResponseDTO_TimeAgo_Days() {
        testPost.setCreatedAt(LocalDateTime.now().minusDays(3));
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));

        PostResponseDTO result = postRestService.getPostById(testPostId);

        assertTrue(result.getTimeAgo().contains("day"));
    }

    @Test
    void testMapToPostResponseDTO_TimeAgo_Weeks() {
        testPost.setCreatedAt(LocalDateTime.now().minusWeeks(2));
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));

        PostResponseDTO result = postRestService.getPostById(testPostId);

        assertTrue(result.getTimeAgo().contains("week"));
    }

    @Test
    void testMapToPostResponseDTO_TimeAgo_Months() {
        testPost.setCreatedAt(LocalDateTime.now().minusMonths(6));
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));

        PostResponseDTO result = postRestService.getPostById(testPostId);

        assertTrue(result.getTimeAgo().contains("month"));
    }

    @Test
    void testMapToPostResponseDTO_TimeAgo_Years() {
        testPost.setCreatedAt(LocalDateTime.now().minusYears(2));
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));

        PostResponseDTO result = postRestService.getPostById(testPostId);

        assertTrue(result.getTimeAgo().contains("year"));
    }

    @Test
    void testMapToPostResponseDTO_WithNullLikes() {
        testPost.setLikes(null);
        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));

        PostResponseDTO result = postRestService.getPostById(testPostId);

        assertNotNull(result);
        assertEquals(0, result.getLikeCount());
    }

    @Test
    void testMapToPostResponseDTO_WithMultipleLikes() {
        UserProfile user2 = UserProfile.builder()
                .id(UUID.randomUUID())
                .nickname("user2")
                .build();
        testPost.getLikes().add(testUser);
        testPost.getLikes().add(user2);

        when(postRepository.findById(testPostId)).thenReturn(Optional.of(testPost));

        PostResponseDTO result = postRestService.getPostById(testPostId);

        assertEquals(2, result.getLikeCount());
        assertEquals(2, result.getLikes().size());
    }
}