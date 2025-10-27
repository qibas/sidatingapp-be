package io.qibas.sidating_app_be.restcontroller;

import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.repository.UserProfileRepository;
import io.qibas.sidating_app_be.restcontroller.PostRestController;
import io.qibas.sidating_app_be.restdto.request.post.CreatePostRequestDto;
import io.qibas.sidating_app_be.restdto.request.post.DeletePostDto;
import io.qibas.sidating_app_be.restdto.request.post.LikePostDto;
import io.qibas.sidating_app_be.restdto.request.post.UpdatePostRequestDto;
import io.qibas.sidating_app_be.restdto.response.BaseResponseDTO;
import io.qibas.sidating_app_be.restdto.response.post.PostResponseDTO;
import io.qibas.sidating_app_be.restservice.PostRestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostRestControllerTest {

    @Mock
    private PostRestService postRestService;

    @Mock
    private UserProfileRepository userProfileRepository;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private PostRestController postRestController;

    private UUID testUserId;
    private UUID testPostId;
    private PostResponseDTO testPostResponse;

    @BeforeEach
    void setUp() {
        testUserId = UUID.randomUUID();
        testPostId = UUID.randomUUID();

        testPostResponse = PostResponseDTO.builder()
                .id(testPostId)
                .userProfileId(testUserId)
                .userProfileName("Test User")
                .imageUrl("http://example.com/image.jpg")
                .caption("Test Caption")
                .createdAt(LocalDateTime.now())
                .likes(Arrays.asList("user1", "user2"))
                .likeCount(2)
                .timeAgo("2 hours ago")
                .build();
    }

    @Test
    void testGetAllPost_NoFilters() {
        List<PostResponseDTO> posts = Arrays.asList(testPostResponse);
        when(postRestService.getAllPosts()).thenReturn(posts);

        ResponseEntity<BaseResponseDTO<List<PostResponseDTO>>> response =
                postRestController.getAllPost(null, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        verify(postRestService, times(1)).getAllPosts();
    }

    @Test
    void testGetAllPost_WithUserId() {
        List<PostResponseDTO> posts = Arrays.asList(testPostResponse);
        when(postRestService.getPostByUserId(testUserId)).thenReturn(posts);

        ResponseEntity<BaseResponseDTO<List<PostResponseDTO>>> response =
                postRestController.getAllPost(testUserId, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        verify(postRestService, times(1)).getPostByUserId(testUserId);
    }

    @Test
    void testGetAllPost_WithDate() {
        String date = "2024-01-15";
        List<PostResponseDTO> posts = Arrays.asList(testPostResponse);
        when(postRestService.getPostByDate(date)).thenReturn(posts);

        ResponseEntity<BaseResponseDTO<List<PostResponseDTO>>> response =
                postRestController.getAllPost(null, date);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        verify(postRestService, times(1)).getPostByDate(date);
    }

    @Test
    void testGetAllPost_WithUserIdAndDate() {
        String date = "2024-01-15";
        List<PostResponseDTO> posts = Arrays.asList(testPostResponse);
        when(postRestService.getPostByUserIdAndDate(testUserId, date)).thenReturn(posts);

        ResponseEntity<BaseResponseDTO<List<PostResponseDTO>>> response =
                postRestController.getAllPost(testUserId, date);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getData().size());
        verify(postRestService, times(1)).getPostByUserIdAndDate(testUserId, date);
    }

    @Test
    void testGetPostDetail_Success() {
        when(postRestService.getPostById(testPostId)).thenReturn(testPostResponse);

        ResponseEntity<BaseResponseDTO<PostResponseDTO>> response =
                postRestController.getPostDetail(testPostId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(testPostId, response.getBody().getData().getId());
        verify(postRestService, times(1)).getPostById(testPostId);
    }

    @Test
    void testGetPostDetail_NotFound() {
        when(postRestService.getPostById(testPostId)).thenReturn(null);

        ResponseEntity<BaseResponseDTO<PostResponseDTO>> response =
                postRestController.getPostDetail(testPostId);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertTrue(response.getBody().getMessage().contains("not found"));
    }

    @Test
    void testGetPostDetail_Exception() {
        when(postRestService.getPostById(testPostId)).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<BaseResponseDTO<PostResponseDTO>> response =
                postRestController.getPostDetail(testPostId);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertTrue(response.getBody().getMessage().contains("Failed to retrieve post"));
    }

    @Test
    void testCreatePost_Success() {
        CreatePostRequestDto createDto = new CreatePostRequestDto();
        createDto.setUserProfileId(testUserId);
        createDto.setImageUrl("http://example.com/new.jpg");
        createDto.setCaption("New post");

        when(bindingResult.hasErrors()).thenReturn(false);
        when(postRestService.createPost(createDto)).thenReturn(testPostResponse);

        ResponseEntity<BaseResponseDTO<PostResponseDTO>> response =
                postRestController.createPost(createDto, bindingResult);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(testPostId, response.getBody().getData().getId());
        verify(postRestService, times(1)).createPost(createDto);
    }

    @Test
    void testCreatePost_ValidationError() {
        CreatePostRequestDto createDto = new CreatePostRequestDto();
        FieldError fieldError = new FieldError("createPostRequestDto", "caption", "required");

        when(bindingResult.hasErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(fieldError));

        ResponseEntity<BaseResponseDTO<PostResponseDTO>> response =
                postRestController.createPost(createDto, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        verify(postRestService, never()).createPost(any());
    }

    @Test
    void testCreatePost_UserNotFound() {
        CreatePostRequestDto createDto = new CreatePostRequestDto();
        createDto.setUserProfileId(testUserId);

        when(bindingResult.hasErrors()).thenReturn(false);
        when(postRestService.createPost(createDto)).thenReturn(null);

        ResponseEntity<BaseResponseDTO<PostResponseDTO>> response =
                postRestController.createPost(createDto, bindingResult);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertTrue(response.getBody().getMessage().contains("not found"));
    }

    @Test
    void testCreatePost_Exception() {
        CreatePostRequestDto createDto = new CreatePostRequestDto();
        createDto.setUserProfileId(testUserId);

        when(bindingResult.hasErrors()).thenReturn(false);
        when(postRestService.createPost(createDto)).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<BaseResponseDTO<PostResponseDTO>> response =
                postRestController.createPost(createDto, bindingResult);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertTrue(response.getBody().getMessage().contains("Failed to create post"));
    }

    @Test
    void testUpdatePost_Success() {
        UpdatePostRequestDto updateDto = new UpdatePostRequestDto();
        updateDto.setId(testPostId);
        updateDto.setCaption("Updated caption");

        when(bindingResult.hasErrors()).thenReturn(false);
        when(postRestService.updatePost(updateDto)).thenReturn(testPostResponse);

        ResponseEntity<BaseResponseDTO<PostResponseDTO>> response =
                postRestController.updatePost(updateDto, bindingResult);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(testPostId, response.getBody().getData().getId());
        verify(postRestService, times(1)).updatePost(updateDto);
    }

    @Test
    void testUpdatePost_ValidationError() {
        UpdatePostRequestDto updateDto = new UpdatePostRequestDto();
        FieldError fieldError = new FieldError("updatePostRequestDto", "id", "required");

        when(bindingResult.hasErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(fieldError));

        ResponseEntity<BaseResponseDTO<PostResponseDTO>> response =
                postRestController.updatePost(updateDto, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        verify(postRestService, never()).updatePost(any());
    }

    @Test
    void testUpdatePost_NotFound() {
        UpdatePostRequestDto updateDto = new UpdatePostRequestDto();
        updateDto.setId(testPostId);

        when(bindingResult.hasErrors()).thenReturn(false);
        when(postRestService.updatePost(updateDto)).thenReturn(null);

        ResponseEntity<BaseResponseDTO<PostResponseDTO>> response =
                postRestController.updatePost(updateDto, bindingResult);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertTrue(response.getBody().getMessage().contains("not found"));
    }

    @Test
    void testUpdatePost_Exception() {
        UpdatePostRequestDto updateDto = new UpdatePostRequestDto();
        updateDto.setId(testPostId);

        when(bindingResult.hasErrors()).thenReturn(false);
        when(postRestService.updatePost(updateDto)).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<BaseResponseDTO<PostResponseDTO>> response =
                postRestController.updatePost(updateDto, bindingResult);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().getData());
        assertTrue(response.getBody().getMessage().contains("Failed to update post"));
    }

    @Test
    void testDeletePost_Success() {
        DeletePostDto deleteDto = new DeletePostDto();
        deleteDto.setId(testPostId);

        when(bindingResult.hasErrors()).thenReturn(false);
        when(postRestService.deletePost(deleteDto)).thenReturn(testPostResponse);

        ResponseEntity<BaseResponseDTO<Void>> response =
                postRestController.deletePost(deleteDto, bindingResult);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("deleted successfully"));
        verify(postRestService, times(1)).deletePost(deleteDto);
    }

    @Test
    void testDeletePost_ValidationError() {
        DeletePostDto deleteDto = new DeletePostDto();
        FieldError fieldError = new FieldError("deletePostDto", "id", "required");

        when(bindingResult.hasErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(fieldError));

        ResponseEntity<BaseResponseDTO<Void>> response =
                postRestController.deletePost(deleteDto, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(postRestService, never()).deletePost(any());
    }

    @Test
    void testDeletePost_NotFound() {
        DeletePostDto deleteDto = new DeletePostDto();
        deleteDto.setId(testPostId);

        when(bindingResult.hasErrors()).thenReturn(false);
        when(postRestService.deletePost(deleteDto)).thenReturn(null);

        ResponseEntity<BaseResponseDTO<Void>> response =
                postRestController.deletePost(deleteDto, bindingResult);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("not found"));
    }

    @Test
    void testDeletePost_Exception() {
        DeletePostDto deleteDto = new DeletePostDto();
        deleteDto.setId(testPostId);

        when(bindingResult.hasErrors()).thenReturn(false);
        when(postRestService.deletePost(deleteDto)).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<BaseResponseDTO<Void>> response =
                postRestController.deletePost(deleteDto, bindingResult);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("Failed to delete post"));
    }

    @Test
    void testLikePost_Success_Like() {
        LikePostDto likeDto = new LikePostDto();
        likeDto.setId(testPostId);
        likeDto.setUserProfileId(testUserId);

        UserProfile user = UserProfile.builder()
                .id(testUserId)
                .nickname("testuser")
                .build();

        PostResponseDTO likedResponse = PostResponseDTO.builder()
                .id(testPostId)
                .likes(Arrays.asList("testuser"))
                .build();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(postRestService.likePost(likeDto)).thenReturn(likedResponse);
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(user));

        ResponseEntity<BaseResponseDTO<Void>> response =
                postRestController.likePost(likeDto, bindingResult);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Post liked successfully", response.getBody().getMessage());
        verify(postRestService, times(1)).likePost(likeDto);
    }

    @Test
    void testLikePost_Success_Unlike() {
        LikePostDto likeDto = new LikePostDto();
        likeDto.setId(testPostId);
        likeDto.setUserProfileId(testUserId);

        UserProfile user = UserProfile.builder()
                .id(testUserId)
                .nickname("testuser")
                .build();

        PostResponseDTO unlikedResponse = PostResponseDTO.builder()
                .id(testPostId)
                .likes(new ArrayList<>())
                .build();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(postRestService.likePost(likeDto)).thenReturn(unlikedResponse);
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.of(user));

        ResponseEntity<BaseResponseDTO<Void>> response =
                postRestController.likePost(likeDto, bindingResult);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Post unliked successfully", response.getBody().getMessage());
    }

    @Test
    void testLikePost_UserNotFound() {
        LikePostDto likeDto = new LikePostDto();
        likeDto.setId(testPostId);
        likeDto.setUserProfileId(testUserId);

        PostResponseDTO likedResponse = PostResponseDTO.builder()
                .id(testPostId)
                .likes(Arrays.asList("testuser"))
                .build();

        when(bindingResult.hasErrors()).thenReturn(false);
        when(postRestService.likePost(likeDto)).thenReturn(likedResponse);
        when(userProfileRepository.findById(testUserId)).thenReturn(Optional.empty());

        ResponseEntity<BaseResponseDTO<Void>> response =
                postRestController.likePost(likeDto, bindingResult);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Post unliked successfully", response.getBody().getMessage());
    }

    @Test
    void testLikePost_ValidationError() {
        LikePostDto likeDto = new LikePostDto();
        FieldError fieldError = new FieldError("likePostDto", "id", "required");

        when(bindingResult.hasErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(fieldError));

        ResponseEntity<BaseResponseDTO<Void>> response =
                postRestController.likePost(likeDto, bindingResult);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(postRestService, never()).likePost(any());
    }

    @Test
    void testLikePost_PostNotFound() {
        LikePostDto likeDto = new LikePostDto();
        likeDto.setId(testPostId);
        likeDto.setUserProfileId(testUserId);

        when(bindingResult.hasErrors()).thenReturn(false);
        when(postRestService.likePost(likeDto)).thenReturn(null);

        ResponseEntity<BaseResponseDTO<Void>> response =
                postRestController.likePost(likeDto, bindingResult);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("not found"));
    }

    @Test
    void testLikePost_Exception() {
        LikePostDto likeDto = new LikePostDto();
        likeDto.setId(testPostId);
        likeDto.setUserProfileId(testUserId);

        when(bindingResult.hasErrors()).thenReturn(false);
        when(postRestService.likePost(likeDto)).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<BaseResponseDTO<Void>> response =
                postRestController.likePost(likeDto, bindingResult);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().getMessage().contains("Failed to process like"));
    }
}