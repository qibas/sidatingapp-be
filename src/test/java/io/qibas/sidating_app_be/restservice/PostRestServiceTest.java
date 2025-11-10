package io.qibas.sidating_app_be.restservice;

import io.qibas.sidating_app_be.model.Post;
import io.qibas.sidating_app_be.model.Role;
import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.repository.PostRepository;
import io.qibas.sidating_app_be.repository.UserProfileRepository;
import io.qibas.sidating_app_be.restdto.request.post.*;
import io.qibas.sidating_app_be.restdto.response.post.PostResponseDTO;
import io.qibas.sidating_app_be.security.jwt.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PostRestServiceImpl Tests")
class PostRestServiceImplTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserProfileRepository userProfileRepository;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private PostRestServiceImpl postRestService;

    private UUID userId;
    private UUID postId;
    private UUID adminId;
    private UserProfile testUser;
    private UserProfile adminUser;
    private Post testPost;
    private Role userRole;
    private Role adminRole;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        postId = UUID.randomUUID();
        adminId = UUID.randomUUID();

        // userRole = Role.builder().id(1L).roleName("User").build();
        // adminRole = Role.builder().id(2L).roleName("Admin").build();

        testUser = UserProfile.builder()
                .id(userId)
                .name("John Doe")
                .nickname("johndoe")
                .email("john@example.com")
                .username("johndoe")
                .role(userRole)
                .build();

        adminUser = UserProfile.builder()
                .id(adminId)
                .name("Admin User")
                .nickname("admin")
                .email("admin@example.com")
                .username("admin")
                .role(adminRole)
                .build();

        testPost = Post.builder()
                .id(postId)
                .userProfileId(userId)
                .userProfile(testUser)
                .imageUrl("https://example.com/image.jpg")
                .caption("Test post caption")
                .createdAt(LocalDateTime.now().minusHours(2))
                .updatedAt(LocalDateTime.now())
                .isActive(true)
                .build();
    }

    @Nested
    @DisplayName("GET - getAllPosts")
    class GetAllPostsTests {

        @Test
        @DisplayName("Should return all posts successfully")
        void testGetAllPosts_Success() {
            List<Post> posts = Arrays.asList(testPost);
            when(postRepository.findAll()).thenReturn(posts);

            List<PostResponseDTO> result = postRestService.getAllPosts();

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(postId, result.get(0).getId());
            assertEquals("John Doe", result.get(0).getUserProfileName());
            verify(postRepository, times(1)).findAll();
        }

        @Test
        @DisplayName("Should return empty list when no posts exist")
        void testGetAllPosts_Empty() {
            when(postRepository.findAll()).thenReturn(new ArrayList<>());

            List<PostResponseDTO> result = postRestService.getAllPosts();

            assertNotNull(result);
            assertTrue(result.isEmpty());
            verify(postRepository, times(1)).findAll();
        }

        @Test
        @DisplayName("Should handle database exception gracefully")
        void testGetAllPosts_Exception() {
            when(postRepository.findAll()).thenThrow(new RuntimeException("DB Error"));

            assertThrows(RuntimeException.class, () -> postRestService.getAllPosts());
            verify(postRepository, times(1)).findAll();
        }
    }

    @Nested
    @DisplayName("GET - getPostByUserId (Admin Only)")
    class GetPostByUserIdTests {

        @Test
        @DisplayName("Should return posts by userId when user is Admin")
        void testGetPostByUserId_AdminSuccess() {
            when(jwtUtils.getCurrentUsername()).thenReturn("admin");
            when(userProfileRepository.findByUsername("admin")).thenReturn(adminUser);
            when(postRepository.findByUserProfileId(userId)).thenReturn(Arrays.asList(testPost));

            List<PostResponseDTO> result = postRestService.getPostByUserId(userId);

            assertNotNull(result);
            assertEquals(1, result.size());
            verify(postRepository, times(1)).findByUserProfileId(userId);
        }

        @Test
        @DisplayName("Should throw SecurityException when user is not Admin")
        void testGetPostByUserId_NotAdmin() {
            when(jwtUtils.getCurrentUsername()).thenReturn("johndoe");
            when(userProfileRepository.findByUsername("johndoe")).thenReturn(testUser);

            assertThrows(SecurityException.class, () -> postRestService.getPostByUserId(userId));
            verify(postRepository, never()).findByUserProfileId(any());
        }

        @Test
        @DisplayName("Should throw UsernameNotFoundException when user not found")
        void testGetPostByUserId_UserNotFound() {
            when(jwtUtils.getCurrentUsername()).thenReturn("unknown");
            when(userProfileRepository.findByUsername("unknown")).thenReturn(null);

            assertThrows(UsernameNotFoundException.class, () -> postRestService.getPostByUserId(userId));
        }
    }

    @Nested
    @DisplayName("GET - getPostByDate")
    class GetPostByDateTests {

        @Test
        @DisplayName("Should return posts by date successfully")
        void testGetPostByDate_Success() {
            String dateString = "2025-11-06";
            LocalDate date = LocalDate.parse(dateString);
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

            when(postRepository.findByCreatedAtBetween(startOfDay, endOfDay))
                    .thenReturn(Arrays.asList(testPost));

            List<PostResponseDTO> result = postRestService.getPostByDate(dateString);

            assertNotNull(result);
            assertEquals(1, result.size());
            verify(postRepository, times(1)).findByCreatedAtBetween(any(LocalDateTime.class), any(LocalDateTime.class));
        }

        @Test
        @DisplayName("Should return empty list when no posts on that date")
        void testGetPostByDate_Empty() {
            String dateString = "2025-11-06";
            LocalDate date = LocalDate.parse(dateString);
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

            when(postRepository.findByCreatedAtBetween(startOfDay, endOfDay))
                    .thenReturn(new ArrayList<>());

            List<PostResponseDTO> result = postRestService.getPostByDate(dateString);

            assertNotNull(result);
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Should throw exception for invalid date format")
        void testGetPostByDate_InvalidFormat() {
            String invalidDate = "2025/11/06";

            assertThrows(Exception.class, () -> postRestService.getPostByDate(invalidDate));
        }
    }

    @Nested
    @DisplayName("GET - getPostByUserIdAndDate (Admin Only)")
    class GetPostByUserIdAndDateTests {

        @Test
        @DisplayName("Should return posts by userId and date when user is Admin")
        void testGetPostByUserIdAndDate_AdminSuccess() {
            String dateString = "2025-11-06";
            LocalDate date = LocalDate.parse(dateString);
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

            when(jwtUtils.getCurrentUsername()).thenReturn("admin");
            when(userProfileRepository.findByUsername("admin")).thenReturn(adminUser);
            when(postRepository.findByUserProfileIdAndCreatedAtBetween(eq(userId), any(), any()))
                    .thenReturn(Arrays.asList(testPost));

            List<PostResponseDTO> result = postRestService.getPostByUserIdAndDate(userId, dateString);

            assertNotNull(result);
            assertEquals(1, result.size());
            verify(postRepository, times(1)).findByUserProfileIdAndCreatedAtBetween(eq(userId), any(), any());
        }

        @Test
        @DisplayName("Should throw SecurityException when user is not Admin")
        void testGetPostByUserIdAndDate_NotAdmin() {
            when(jwtUtils.getCurrentUsername()).thenReturn("johndoe");
            when(userProfileRepository.findByUsername("johndoe")).thenReturn(testUser);

            assertThrows(SecurityException.class, 
                () -> postRestService.getPostByUserIdAndDate(userId, "2025-11-06"));
        }
    }

    @Nested
    @DisplayName("GET - getPostById")
    class GetPostByIdTests {

        @Test
        @DisplayName("Should return post by id successfully")
        void testGetPostById_Success() {
            when(postRepository.findById(postId)).thenReturn(Optional.of(testPost));

            PostResponseDTO result = postRestService.getPostById(postId);

            assertNotNull(result);
            assertEquals(postId, result.getId());
            assertEquals("John Doe", result.getUserProfileName());
            assertEquals("Test post caption", result.getCaption());
            verify(postRepository, times(1)).findById(postId);
        }

        @Test
        @DisplayName("Should return null when post not found")
        void testGetPostById_NotFound() {
            when(postRepository.findById(postId)).thenReturn(Optional.empty());

            PostResponseDTO result = postRestService.getPostById(postId);

            assertNull(result);
            verify(postRepository, times(1)).findById(postId);
        }

        @Test
        @DisplayName("Should handle null userProfile gracefully")
        void testGetPostById_NullUserProfile() {
            testPost.setUserProfile(null);
            when(postRepository.findById(postId)).thenReturn(Optional.of(testPost));

            PostResponseDTO result = postRestService.getPostById(postId);

            assertNotNull(result);
            assertEquals("Unknown User", result.getUserProfileName());
        }

        @Test
        @DisplayName("Should calculate timeAgo correctly")
        void testGetPostById_TimeAgoCalculation() {
            testPost.setCreatedAt(LocalDateTime.now().minusHours(5));
            when(postRepository.findById(postId)).thenReturn(Optional.of(testPost));

            PostResponseDTO result = postRestService.getPostById(postId);

            assertNotNull(result);
            assertTrue(result.getTimeAgo().contains("hour"));
        }
    }

    @Nested
    @DisplayName("POST - createPost")
    class CreatePostTests {

        @Test
        @DisplayName("Should create post successfully")
        void testCreatePost_Success() {
            CreatePostRequestDto createDto = CreatePostRequestDto.builder()
                    .imageUrl("https://example.com/new.jpg")
                    .caption("New post")
                    .build();

            when(jwtUtils.getCurrentUsername()).thenReturn("johndoe");
            when(userProfileRepository.findByUsername("johndoe")).thenReturn(testUser);
            when(postRepository.save(any(Post.class))).thenReturn(testPost);

            PostResponseDTO result = postRestService.createPost(createDto);

            assertNotNull(result);
            assertEquals(postId, result.getId());
            assertEquals("John Doe", result.getUserProfileName());
            verify(postRepository, times(1)).save(any(Post.class));
        }

        @Test
        @DisplayName("Should throw UsernameNotFoundException when user not authenticated")
        void testCreatePost_NotAuthenticated() {
            CreatePostRequestDto createDto = CreatePostRequestDto.builder()
                    .imageUrl("https://example.com/new.jpg")
                    .caption("New post")
                    .build();

            when(jwtUtils.getCurrentUsername()).thenReturn(null);
            when(userProfileRepository.findByUsername(null)).thenReturn(null);

            assertThrows(UsernameNotFoundException.class, () -> postRestService.createPost(createDto));
            verify(postRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when save fails")
        void testCreatePost_SaveFailed() {
            CreatePostRequestDto createDto = CreatePostRequestDto.builder()
                    .imageUrl("https://example.com/new.jpg")
                    .caption("New post")
                    .build();

            when(jwtUtils.getCurrentUsername()).thenReturn("johndoe");
            when(userProfileRepository.findByUsername("johndoe")).thenReturn(testUser);
            when(postRepository.save(any(Post.class))).thenThrow(new RuntimeException("DB Error"));

            assertThrows(RuntimeException.class, () -> postRestService.createPost(createDto));
        }
    }

    @Nested
    @DisplayName("PUT - updatePost")
    class UpdatePostTests {

        @Test
        @DisplayName("Should update post successfully by owner")
        void testUpdatePost_OwnerSuccess() {
            UpdatePostRequestDto updateDto = UpdatePostRequestDto.builder()
                    .id(postId)
                    .caption("Updated caption")
                    .imageUrl("https://example.com/updated.jpg")
                    .isActive(true)
                    .build();

            when(jwtUtils.getCurrentUsername()).thenReturn("johndoe");
            when(userProfileRepository.findByUsername("johndoe")).thenReturn(testUser);
            when(postRepository.findById(postId)).thenReturn(Optional.of(testPost));
            when(postRepository.save(any(Post.class))).thenReturn(testPost);

            PostResponseDTO result = postRestService.updatePost(updateDto);

            assertNotNull(result);
            assertEquals(postId, result.getId());
            verify(postRepository, times(1)).save(any(Post.class));
        }

        @Test
        @DisplayName("Should allow admin to update any post")
        void testUpdatePost_AdminSuccess() {
            UpdatePostRequestDto updateDto = UpdatePostRequestDto.builder()
                    .id(postId)
                    .caption("Admin updated")
                    .build();

            when(jwtUtils.getCurrentUsername()).thenReturn("admin");
            when(userProfileRepository.findByUsername("admin")).thenReturn(adminUser);
            when(postRepository.findById(postId)).thenReturn(Optional.of(testPost));
            when(postRepository.save(any(Post.class))).thenReturn(testPost);

            PostResponseDTO result = postRestService.updatePost(updateDto);

            assertNotNull(result);
            verify(postRepository, times(1)).save(any(Post.class));
        }

        @Test
        @DisplayName("Should throw SecurityException when user is not owner or admin")
        void testUpdatePost_Unauthorized() {
            UUID otherUserId = UUID.randomUUID();
            UserProfile otherUser = UserProfile.builder()
                    .id(otherUserId)
                    .username("otheruser")
                    .role(userRole)
                    .build();

            UpdatePostRequestDto updateDto = UpdatePostRequestDto.builder()
                    .id(postId)
                    .caption("Hacked!")
                    .build();

            when(jwtUtils.getCurrentUsername()).thenReturn("otheruser");
            when(userProfileRepository.findByUsername("otheruser")).thenReturn(otherUser);
            when(postRepository.findById(postId)).thenReturn(Optional.of(testPost));

            assertThrows(SecurityException.class, () -> postRestService.updatePost(updateDto));
            verify(postRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should return null when post not found")
        void testUpdatePost_PostNotFound() {
            UpdatePostRequestDto updateDto = UpdatePostRequestDto.builder()
                    .id(postId)
                    .caption("Updated")
                    .build();

            when(postRepository.findById(postId)).thenReturn(Optional.empty());

            PostResponseDTO result = postRestService.updatePost(updateDto);

            assertNull(result);
            verify(postRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when user profile not found in update")
        void testUpdatePost_UserNotFound() {
            UpdatePostRequestDto updateDto = UpdatePostRequestDto.builder()
                    .id(postId)
                    .caption("Updated")
                    .build();

            when(jwtUtils.getCurrentUsername()).thenReturn("johndoe");
            when(userProfileRepository.findByUsername("johndoe")).thenReturn(testUser);
            when(postRepository.findById(postId)).thenReturn(Optional.of(testPost));
            when(userProfileRepository.findById(userId)).thenReturn(Optional.empty());

            assertThrows(IllegalArgumentException.class, () -> postRestService.updatePost(updateDto));
        }
    }

    @Nested
    @DisplayName("DELETE - deletePost")
    class DeletePostTests {

        @Test
        @DisplayName("Should delete post successfully by owner")
        void testDeletePost_OwnerSuccess() {
            DeletePostDto deleteDto = DeletePostDto.builder().id(postId).build();

            when(jwtUtils.getCurrentUsername()).thenReturn("johndoe");
            when(userProfileRepository.findByUsername("johndoe")).thenReturn(testUser);
            when(postRepository.findById(postId)).thenReturn(Optional.of(testPost));

            postRestService.deletePost(deleteDto);

            verify(postRepository, times(1)).delete(testPost);
        }

        @Test
        @DisplayName("Should allow admin to delete any post")
        void testDeletePost_AdminSuccess() {
            DeletePostDto deleteDto = DeletePostDto.builder().id(postId).build();

            when(jwtUtils.getCurrentUsername()).thenReturn("admin");
            when(userProfileRepository.findByUsername("admin")).thenReturn(adminUser);
            when(postRepository.findById(postId)).thenReturn(Optional.of(testPost));

            postRestService.deletePost(deleteDto);

            verify(postRepository, times(1)).delete(testPost);
        }

        @Test
        @DisplayName("Should throw SecurityException when user is not owner or admin")
        void testDeletePost_Unauthorized() {
            UUID otherUserId = UUID.randomUUID();
            UserProfile otherUser = UserProfile.builder()
                    .id(otherUserId)
                    .username("otheruser")
                    .role(userRole)
                    .build();

            DeletePostDto deleteDto = DeletePostDto.builder().id(postId).build();

            when(jwtUtils.getCurrentUsername()).thenReturn("otheruser");
            when(userProfileRepository.findByUsername("otheruser")).thenReturn(otherUser);
            when(postRepository.findById(postId)).thenReturn(Optional.of(testPost));

            assertThrows(SecurityException.class, () -> postRestService.deletePost(deleteDto));
            verify(postRepository, never()).delete(any());
        }

        @Test
        @DisplayName("Should handle gracefully when post not found")
        void testDeletePost_PostNotFound() {
            DeletePostDto deleteDto = DeletePostDto.builder().id(postId).build();

            when(postRepository.findById(postId)).thenReturn(Optional.empty());

            postRestService.deletePost(deleteDto);

            verify(postRepository, never()).delete(any());
        }
    }

    @Nested
    @DisplayName("POST - likePost")
    class LikePostTests {

        @Test
        @DisplayName("Should like post successfully (toggle like)")
        void testLikePost_Like() {
            LikePostDto likeDto = LikePostDto.builder().id(postId).build();

            when(jwtUtils.getCurrentUsername()).thenReturn("johndoe");
            when(userProfileRepository.findByUsername("johndoe")).thenReturn(testUser);
            when(postRepository.findById(postId)).thenReturn(Optional.of(testPost));
            when(postRepository.save(any(Post.class))).thenReturn(testPost);

            // ✅ Method returns void, so we just verify it doesn't throw exception
            assertDoesNotThrow(() -> postRestService.likePost(likeDto));
            
            verify(postRepository, times(1)).findById(postId);
            verify(postRepository, times(1)).save(any(Post.class));
        }

        @Test
        @DisplayName("Should unlike post successfully (toggle unlike)")
        void testLikePost_Unlike() {
            testPost.getLikes().add(testUser);
            LikePostDto likeDto = LikePostDto.builder().id(postId).build();

            when(jwtUtils.getCurrentUsername()).thenReturn("johndoe");
            when(userProfileRepository.findByUsername("johndoe")).thenReturn(testUser);
            when(postRepository.findById(postId)).thenReturn(Optional.of(testPost));
            when(postRepository.save(any(Post.class))).thenReturn(testPost);

            // ✅ Should remove user from likes
            assertDoesNotThrow(() -> postRestService.likePost(likeDto));
            
            verify(postRepository, times(1)).save(any(Post.class));
        }

        @Test
        @DisplayName("Should handle null likes list")
        void testLikePost_NullLikesList() {
            testPost.setLikes(null);
            LikePostDto likeDto = LikePostDto.builder().id(postId).build();

            when(jwtUtils.getCurrentUsername()).thenReturn("johndoe");
            when(userProfileRepository.findByUsername("johndoe")).thenReturn(testUser);
            when(postRepository.findById(postId)).thenReturn(Optional.of(testPost));
            when(postRepository.save(any(Post.class))).thenReturn(testPost);

            // ✅ Should initialize likes list and add user
            assertDoesNotThrow(() -> postRestService.likePost(likeDto));
            
            verify(postRepository, times(1)).save(any(Post.class));
        }

        @Test
        @DisplayName("Should return gracefully when post not found")
        void testLikePost_PostNotFound() {
            LikePostDto likeDto = LikePostDto.builder().id(postId).build();

            when(postRepository.findById(postId)).thenReturn(Optional.empty());

            // ✅ Method returns early if post is null - no exception thrown
            assertDoesNotThrow(() -> postRestService.likePost(likeDto));
            
            verify(postRepository, times(1)).findById(postId);
            verify(postRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw UsernameNotFoundException when user not authenticated")
        void testLikePost_NotAuthenticated() {
            LikePostDto likeDto = LikePostDto.builder().id(postId).build();

            when(postRepository.findById(postId)).thenReturn(Optional.of(testPost));
            when(jwtUtils.getCurrentUsername()).thenReturn(null);
            when(userProfileRepository.findByUsername(null)).thenReturn(null);

            // ✅ Should throw UsernameNotFoundException from getAuthenticatedUser()
            assertThrows(UsernameNotFoundException.class, () -> postRestService.likePost(likeDto));
        }

        @Test
        @DisplayName("Should handle database save exception")
        void testLikePost_SaveException() {
            LikePostDto likeDto = LikePostDto.builder().id(postId).build();

            when(jwtUtils.getCurrentUsername()).thenReturn("johndoe");
            when(userProfileRepository.findByUsername("johndoe")).thenReturn(testUser);
            when(postRepository.findById(postId)).thenReturn(Optional.of(testPost));
            when(postRepository.save(any(Post.class)))
                    .thenThrow(new RuntimeException("Database error"));

            // ✅ Should propagate the exception
            assertThrows(RuntimeException.class, () -> postRestService.likePost(likeDto));
        }

        @Test
        @DisplayName("Should correctly toggle like state multiple times")
        void testLikePost_ToggleLikesMultipleTimes() {
            LikePostDto likeDto = LikePostDto.builder().id(postId).build();

            when(jwtUtils.getCurrentUsername()).thenReturn("johndoe");
            when(userProfileRepository.findByUsername("johndoe")).thenReturn(testUser);
            when(postRepository.findById(postId)).thenReturn(Optional.of(testPost));
            when(postRepository.save(any(Post.class))).thenReturn(testPost);

            // First like
            assertDoesNotThrow(() -> postRestService.likePost(likeDto));
            verify(postRepository, times(1)).save(any(Post.class));

            // Reset mocks
            reset(postRepository);
            when(postRepository.findById(postId)).thenReturn(Optional.of(testPost));
            when(postRepository.save(any(Post.class))).thenReturn(testPost);

            // Second like (unlike)
            assertDoesNotThrow(() -> postRestService.likePost(likeDto));
            verify(postRepository, times(1)).save(any(Post.class));
        }
    }

    @Nested
    @DisplayName("GET - getPostBySorting")
    class GetPostBySortingTests {

        @Test
        @DisplayName("Should sort posts by newest (descending)")
        void testGetPostBySorting_Newest() {
            Post oldPost = Post.builder()
                    .id(UUID.randomUUID())
                    .createdAt(LocalDateTime.now().minusDays(1))
                    .build();

            List<Post> unsortedPosts = Arrays.asList(oldPost, testPost);
            when(postRepository.findAll()).thenReturn(unsortedPosts);

            List<PostResponseDTO> result = postRestService.getPostBySorting("newest");

            assertNotNull(result);
            assertEquals(2, result.size());
            assertTrue(result.get(0).getCreatedAt().isAfter(result.get(1).getCreatedAt()));
        }

        @Test
        @DisplayName("Should sort posts by latest (ascending)")
        void testGetPostBySorting_Latest() {
            Post oldPost = Post.builder()
                    .id(UUID.randomUUID())
                    .createdAt(LocalDateTime.now().minusDays(1))
                    .userProfile(testUser)
                    .build();

            List<Post> unsortedPosts = Arrays.asList(testPost, oldPost);
            when(postRepository.findAll()).thenReturn(unsortedPosts);

            List<PostResponseDTO> result = postRestService.getPostBySorting("latest");

            assertNotNull(result);
            assertEquals(2, result.size());
            assertTrue(result.get(0).getCreatedAt().isBefore(result.get(1).getCreatedAt()));
        }

        @Test
        @DisplayName("Should return unsorted list for invalid sort parameter")
        void testGetPostBySorting_InvalidParam() {
            when(postRepository.findAll()).thenReturn(Arrays.asList(testPost));

            List<PostResponseDTO> result = postRestService.getPostBySorting("invalid");

            assertNotNull(result);
            assertEquals(1, result.size());
        }
    }
}