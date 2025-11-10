package io.qibas.sidating_app_be.restcontroller;

import io.qibas.sidating_app_be.restdto.request.post.*;
import io.qibas.sidating_app_be.restdto.response.BaseResponseDTO;
import io.qibas.sidating_app_be.restdto.response.post.PostResponseDTO;
import io.qibas.sidating_app_be.restservice.PostRestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PostRestController Tests")
class PostRestControllerImplTest {

    @Mock
    private PostRestService postRestService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private PostRestController postRestController;

    private UUID testPostId;
    private UUID testUserId;
    private PostResponseDTO mockPostResponse;

    @BeforeEach
    void setUp() {
        testPostId = UUID.randomUUID();
        testUserId = UUID.randomUUID();

        mockPostResponse = PostResponseDTO.builder()
                .id(testPostId)
                .userProfileId(testUserId)
                .userProfileName("Test User")
                .caption("Test caption")
                .imageUrl("https://example.com/image.jpg")
                .createdAt(LocalDateTime.now())
                .likes(new ArrayList<>())
                .likeCount(0)
                .timeAgo("2 hours ago")
                .build();
    }

    @Nested
    @DisplayName("GET /api/posts - getAllPost")
    class GetAllPostTests {

        @Test
        @DisplayName("Should return all posts with 200 status")
        void testGetAllPost_NoFilter_Success() {
            List<PostResponseDTO> posts = Arrays.asList(mockPostResponse);
            when(postRestService.getAllPosts()).thenReturn(posts);

            ResponseEntity<BaseResponseDTO<List<PostResponseDTO>>> response = 
                postRestController.getAllPost(null, null, null);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(200, response.getBody().getStatus());
            assertEquals("Posts retrieved successfully", response.getBody().getMessage());
            assertEquals(1, response.getBody().getData().size());
            verify(postRestService, times(1)).getAllPosts();
        }

        @Test
        @DisplayName("Should filter posts by userId")
        void testGetAllPost_FilterByUserId() {
            List<PostResponseDTO> posts = Arrays.asList(mockPostResponse);
            when(postRestService.getPostByUserId(testUserId)).thenReturn(posts);

            ResponseEntity<BaseResponseDTO<List<PostResponseDTO>>> response = 
                postRestController.getAllPost(testUserId, null, null);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(1, response.getBody().getData().size());
            verify(postRestService, times(1)).getPostByUserId(testUserId);
        }

        @Test
        @DisplayName("Should filter posts by date")
        void testGetAllPost_FilterByDate() {
            String date = "2025-11-06";
            List<PostResponseDTO> posts = Arrays.asList(mockPostResponse);
            when(postRestService.getPostByDate(date)).thenReturn(posts);

            ResponseEntity<BaseResponseDTO<List<PostResponseDTO>>> response = 
                postRestController.getAllPost(null, date, null);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(1, response.getBody().getData().size());
            verify(postRestService, times(1)).getPostByDate(date);
        }

        @Test
        @DisplayName("Should filter posts by userId and date")
        void testGetAllPost_FilterByUserIdAndDate() {
            String date = "2025-11-06";
            List<PostResponseDTO> posts = Arrays.asList(mockPostResponse);
            when(postRestService.getPostByUserIdAndDate(testUserId, date)).thenReturn(posts);

            ResponseEntity<BaseResponseDTO<List<PostResponseDTO>>> response = 
                postRestController.getAllPost(testUserId, date, null);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(1, response.getBody().getData().size());
            verify(postRestService, times(1)).getPostByUserIdAndDate(testUserId, date);
        }

        @Test
        @DisplayName("Should sort posts by sortBy parameter")
        void testGetAllPost_SortBy() {
            List<PostResponseDTO> posts = Arrays.asList(mockPostResponse);
            when(postRestService.getPostBySorting("newest")).thenReturn(posts);

            ResponseEntity<BaseResponseDTO<List<PostResponseDTO>>> response = 
                postRestController.getAllPost(null, null, "newest");

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(1, response.getBody().getData().size());
            verify(postRestService, times(1)).getPostBySorting("newest");
        }

        @Test
        @DisplayName("Should return empty list when no posts exist")
        void testGetAllPost_Empty() {
            when(postRestService.getAllPosts()).thenReturn(new ArrayList<>());

            ResponseEntity<BaseResponseDTO<List<PostResponseDTO>>> response = 
                postRestController.getAllPost(null, null, null);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertTrue(response.getBody().getData().isEmpty());
        }
    }

    @Nested
    @DisplayName("GET /api/posts/{id} - getPost")
    class GetPostTests {

        @Test
        @DisplayName("Should return post detail with 200 status")
        void testGetPost_Success() {
            when(postRestService.getPostById(testPostId)).thenReturn(mockPostResponse);

            ResponseEntity<BaseResponseDTO<PostResponseDTO>> response = 
                postRestController.getPost(testPostId);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(200, response.getBody().getStatus());
            assertEquals("Post retrieved successfully", response.getBody().getMessage());
            assertEquals(testPostId, response.getBody().getData().getId());
            verify(postRestService, times(1)).getPostById(testPostId);
        }

        @Test
        @DisplayName("Should return 404 when post not found")
        void testGetPost_NotFound() {
            when(postRestService.getPostById(testPostId)).thenReturn(null);

            ResponseEntity<BaseResponseDTO<PostResponseDTO>> response = 
                postRestController.getPost(testPostId);

            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
            assertEquals(404, response.getBody().getStatus());
            assertTrue(response.getBody().getMessage().contains("not found"));
            assertNull(response.getBody().getData());
        }

        @Test
        @DisplayName("Should handle service exception gracefully")
        void testGetPost_Exception() {
            when(postRestService.getPostById(testPostId))
                .thenThrow(new RuntimeException("Database error"));

            ResponseEntity<BaseResponseDTO<PostResponseDTO>> response = 
                postRestController.getPost(testPostId);

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertEquals(500, response.getBody().getStatus());
        }
    }

    @Nested
    @DisplayName("POST /api/posts/create - createPost")
    class CreatePostTests {

        @Test
        @DisplayName("Should create post with 201 status")
        void testCreatePost_Success() {
            CreatePostRequestDto createDto = CreatePostRequestDto.builder()
                    .imageUrl("https://example.com/new.jpg")
                    .caption("New post")
                    .build();

            when(bindingResult.hasFieldErrors()).thenReturn(false);
            when(postRestService.createPost(any(CreatePostRequestDto.class)))
                    .thenReturn(mockPostResponse);

            ResponseEntity<BaseResponseDTO<PostResponseDTO>> response = 
                postRestController.createPost(createDto, bindingResult);

            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            assertEquals(201, response.getBody().getStatus());
            assertEquals("Post created successfully", response.getBody().getMessage());
            assertNotNull(response.getBody().getData());
            verify(postRestService, times(1)).createPost(any());
        }

        @Test
        @DisplayName("Should return 400 when validation fails")
        void testCreatePost_ValidationError() {
            CreatePostRequestDto createDto = CreatePostRequestDto.builder().build();
            FieldError error = new FieldError("createDto", "caption", "required");

            when(bindingResult.hasFieldErrors()).thenReturn(true);
            when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(error));

            ResponseEntity<BaseResponseDTO<PostResponseDTO>> response = 
                postRestController.createPost(createDto, bindingResult);

            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals(400, response.getBody().getStatus());
            assertTrue(response.getBody().getMessage().contains("required"));
            verify(postRestService, never()).createPost(any());
        }

        @Test
        @DisplayName("Should return 500 when user not found")
        void testCreatePost_UserNotFound() {
            CreatePostRequestDto createDto = CreatePostRequestDto.builder()
                    .imageUrl("https://example.com/new.jpg")
                    .caption("New post")
                    .build();

            when(bindingResult.hasFieldErrors()).thenReturn(false);
            when(postRestService.createPost(any())).thenReturn(null);

            ResponseEntity<BaseResponseDTO<PostResponseDTO>> response = 
                postRestController.createPost(createDto, bindingResult);

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertEquals(500, response.getBody().getStatus());
            assertTrue(response.getBody().getMessage().contains("Gagal"));
        }

        @Test
        @DisplayName("Should handle IllegalArgumentException from service")
        void testCreatePost_IllegalArgument() {
            CreatePostRequestDto createDto = CreatePostRequestDto.builder()
                    .imageUrl("https://example.com/new.jpg")
                    .caption("New post")
                    .build();

            when(bindingResult.hasFieldErrors()).thenReturn(false);
            when(postRestService.createPost(any()))
                    .thenThrow(new IllegalArgumentException("User not found"));

            ResponseEntity<BaseResponseDTO<PostResponseDTO>> response = 
                postRestController.createPost(createDto, bindingResult);

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertEquals(500, response.getBody().getStatus());
            assertTrue(response.getBody().getMessage().contains("User not found"));
        }
    }

    @Nested
    @DisplayName("PUT /api/posts/update - updatePost")
    class UpdatePostTests {

        @Test
        @DisplayName("Should update post with 200 status")
        void testUpdatePost_Success() {
            UpdatePostRequestDto updateDto = UpdatePostRequestDto.builder()
                    .id(testPostId)
                    .caption("Updated caption")
                    .imageUrl("https://example.com/updated.jpg")
                    .isActive(true)
                    .build();

            when(bindingResult.hasFieldErrors()).thenReturn(false);
            when(postRestService.updatePost(any(UpdatePostRequestDto.class)))
                    .thenReturn(mockPostResponse);

            ResponseEntity<BaseResponseDTO<PostResponseDTO>> response = 
                postRestController.updatePost(updateDto, bindingResult);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(200, response.getBody().getStatus());
            assertEquals("Post updated successfully", response.getBody().getMessage());
            assertNotNull(response.getBody().getData());
            verify(postRestService, times(1)).updatePost(any());
        }

        @Test
        @DisplayName("Should return 400 when validation fails")
        void testUpdatePost_ValidationError() {
            UpdatePostRequestDto updateDto = UpdatePostRequestDto.builder().build();
            FieldError error = new FieldError("updateDto", "id", "required");

            when(bindingResult.hasFieldErrors()).thenReturn(true);
            when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(error));

            ResponseEntity<BaseResponseDTO<PostResponseDTO>> response = 
                postRestController.updatePost(updateDto, bindingResult);

            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            verify(postRestService, never()).updatePost(any());
        }

        @Test
        @DisplayName("Should return 500 when post not found")
        void testUpdatePost_PostNotFound() {
            UpdatePostRequestDto updateDto = UpdatePostRequestDto.builder()
                    .id(testPostId)
                    .caption("Updated")
                    .build();

            when(bindingResult.hasFieldErrors()).thenReturn(false);
            when(postRestService.updatePost(any())).thenReturn(null);

            ResponseEntity<BaseResponseDTO<PostResponseDTO>> response = 
                postRestController.updatePost(updateDto, bindingResult);

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("not found"));
        }

        @Test
        @DisplayName("Should handle SecurityException from service")
        void testUpdatePost_Unauthorized() {
            UpdatePostRequestDto updateDto = UpdatePostRequestDto.builder()
                    .id(testPostId)
                    .caption("Hacked!")
                    .build();

            when(bindingResult.hasFieldErrors()).thenReturn(false);
            when(postRestService.updatePost(any()))
                    .thenThrow(new SecurityException("Not authorized"));

            ResponseEntity<BaseResponseDTO<PostResponseDTO>> response = 
                postRestController.updatePost(updateDto, bindingResult);

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("Not authorized"));
        }
    }

    @Nested
    @DisplayName("DELETE /api/posts/delete - deletePost")
    class DeletePostTests {

        @Test
        @DisplayName("Should delete post with 200 status")
        void testDeletePost_Success() {
            DeletePostDto deleteDto = DeletePostDto.builder().id(testPostId).build();

            when(bindingResult.hasFieldErrors()).thenReturn(false);
            when(postRestService.getPostById(testPostId)).thenReturn(mockPostResponse);
            doNothing().when(postRestService).deletePost(any());

            ResponseEntity<BaseResponseDTO<Void>> response = 
                postRestController.deletePost(deleteDto, bindingResult);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(200, response.getBody().getStatus());
            assertEquals("Post deleted successfully", response.getBody().getMessage());
            verify(postRestService, times(1)).deletePost(any());
        }

        @Test
        @DisplayName("Should return 400 when validation fails")
        void testDeletePost_ValidationError() {
            DeletePostDto deleteDto = DeletePostDto.builder().build();
            FieldError error = new FieldError("deleteDto", "id", "required");

            when(bindingResult.hasFieldErrors()).thenReturn(true);
            when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(error));

            ResponseEntity<BaseResponseDTO<Void>> response = 
                postRestController.deletePost(deleteDto, bindingResult);

            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            verify(postRestService, never()).deletePost(any());
        }

        @Test
        @DisplayName("Should return 500 when post not found")
        void testDeletePost_PostNotFound() {
            DeletePostDto deleteDto = DeletePostDto.builder().id(testPostId).build();

            when(bindingResult.hasFieldErrors()).thenReturn(false);
            when(postRestService.getPostById(testPostId)).thenReturn(null);

            ResponseEntity<BaseResponseDTO<Void>> response = 
                postRestController.deletePost(deleteDto, bindingResult);

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("not found"));
            verify(postRestService, never()).deletePost(any());
        }

        @Test
        @DisplayName("Should handle SecurityException from service")
        void testDeletePost_Unauthorized() {
            DeletePostDto deleteDto = DeletePostDto.builder().id(testPostId).build();

            when(bindingResult.hasFieldErrors()).thenReturn(false);
            when(postRestService.getPostById(testPostId)).thenReturn(mockPostResponse);
            doThrow(new SecurityException("Not authorized"))
                    .when(postRestService).deletePost(any());

            ResponseEntity<BaseResponseDTO<Void>> response = 
                postRestController.deletePost(deleteDto, bindingResult);

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("Not authorized"));
        }
    }

    @Nested
    @DisplayName("POST /api/posts/like - likePost")
    class LikePostTests {

        @Test
        @DisplayName("Should like post with 200 status")
        void testLikePost_Success() {
            LikePostDto likeDto = LikePostDto.builder().id(testPostId).build();

            when(bindingResult.hasFieldErrors()).thenReturn(false);
            when(postRestService.getPostById(testPostId)).thenReturn(mockPostResponse);
            // ✅ likePost is void, so use doNothing()
            doNothing().when(postRestService).likePost(any(LikePostDto.class));

            ResponseEntity<BaseResponseDTO<Void>> response = 
                postRestController.likePost(likeDto, bindingResult);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(200, response.getBody().getStatus());
            assertEquals("Post liked successfully", response.getBody().getMessage());
            verify(postRestService, times(1)).likePost(any());
        }

        @Test
        @DisplayName("Should return 400 when validation fails")
        void testLikePost_ValidationError() {
            LikePostDto likeDto = LikePostDto.builder().build();
            FieldError error = new FieldError("likeDto", "id", "required");

            when(bindingResult.hasFieldErrors()).thenReturn(true);
            when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(error));

            ResponseEntity<BaseResponseDTO<Void>> response = 
                postRestController.likePost(likeDto, bindingResult);

            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            verify(postRestService, never()).likePost(any());
        }

        @Test
        @DisplayName("Should return 400 when post ID is null")
        void testLikePost_NullPostId() {
            LikePostDto likeDto = LikePostDto.builder().id(null).build();

            when(bindingResult.hasFieldErrors()).thenReturn(false);

            ResponseEntity<BaseResponseDTO<Void>> response = 
                postRestController.likePost(likeDto, bindingResult);

            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("Post ID is required"));
        }

        @Test
        @DisplayName("Should return 500 when post not found")
        void testLikePost_PostNotFound() {
            LikePostDto likeDto = LikePostDto.builder().id(testPostId).build();

            when(bindingResult.hasFieldErrors()).thenReturn(false);
            when(postRestService.getPostById(testPostId)).thenReturn(null);

            ResponseEntity<BaseResponseDTO<Void>> response = 
                postRestController.likePost(likeDto, bindingResult);

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("not found"));
            verify(postRestService, never()).likePost(any());
        }

        @Test
        @DisplayName("Should handle exception from service")
        void testLikePost_Exception() {
            LikePostDto likeDto = LikePostDto.builder().id(testPostId).build();

            when(bindingResult.hasFieldErrors()).thenReturn(false);
            when(postRestService.getPostById(testPostId)).thenReturn(mockPostResponse);
            // ✅ Void method throws exception
            doThrow(new RuntimeException("Database error"))
                    .when(postRestService).likePost(any());

            ResponseEntity<BaseResponseDTO<Void>> response = 
                postRestController.likePost(likeDto, bindingResult);

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertTrue(response.getBody().getMessage().contains("error occurred"));
        }

        // @Test
        // @DisplayName("Should handle UsernameNotFoundException from service")
        // void testLikePost_UserNotAuthenticated() {
        //     LikePostDto likeDto = LikePostDto.builder().id(testPostId).build();

        //     when(bindingResult.hasFieldErrors()).thenReturn(false);
        //     when(postRestService.getPostById(testPostId)).thenReturn(mockPostResponse);
        //     doThrow(new UsernameNotFoundException("User not found"))
        //             .when(postRestService).likePost(any());

        //     ResponseEntity<BaseResponseDTO<Void>> response = 
        //         postRestController.likePost(likeDto, bindingResult);

        //     assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        //     assertTrue(response.getBody().getMessage().contains("User not found"));
        // }
    }
}