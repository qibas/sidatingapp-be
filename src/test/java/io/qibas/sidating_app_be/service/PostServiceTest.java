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
import java.util.List;
import java.util.UUID;
import java.util.Optional;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import org.springframework.test.context.ActiveProfiles;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserProfileService userProfileService;

    @InjectMocks
    private PostServiceImpl postService;

    private UserProfile user;

    private Post post;
    private Post post1;
    private CreatePostDto createPostDto;
    private UpdatePostDto updatePostDto;

    @BeforeEach
    void setUp() {
        user = UserProfile.builder()
                .id(UUID.randomUUID())
                .name("User")
                .nickname("user123")
                .gender("MALE")
                .birthdate(LocalDate.of(2000, 1, 1))
                .email("user@example.com")
                .phoneNumber("1234567890")
                .isActive(true)
                .build();


        post = Post.builder()
                .id(UUID.randomUUID())
                .userProfileId(user.getId())
                .userProfile(user)
                .caption("Hello")
                .imageUrl("https://example.com/image1.jpg")
                .createdAt(LocalDateTime.now())
                .build();


        post1 = Post.builder()
                .id(UUID.randomUUID())
                .userProfileId(user.getId())
                .userProfile(user)
                .caption("World")
                .imageUrl("https://example.com/image2.jpg")
                .createdAt(LocalDateTime.now().minusHours(1))
                .build();

        createPostDto = CreatePostDto.builder()
                .userProfileId(user.getId())
                .caption("Test Post")
                .imageUrl("https://example.com/test.jpg")
                .isActive(true)
                .build();

        updatePostDto = UpdatePostDto.builder()
                .id(post.getId())
                .userProfileId(user.getId())
                .caption("Updated Post")
                .imageUrl("https://example.com/updated.jpg")
                .isActive(true)
                .build();
    }

    @Test
    void testCreatePostSuccess() {
        when(userProfileService.getAllUserProfile()).thenReturn(List.of(user));
        when(postRepository.save(any(Post.class))).thenReturn(post);

        Post result = postService.createPost(createPostDto);

        assertNotNull(result);
        verify(postRepository).save(any(Post.class));
    }

    @Test
    void testCreatePostUserNotFound() {
        when(userProfileService.getAllUserProfile()).thenReturn(List.of());

        Post result = postService.createPost(createPostDto);

        assertNull(result);
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testGetAllPostWithUserId() {
        List<Post> posts = List.of(post, post1);
        when(postRepository.findAll()).thenReturn(posts);

        List<Post> result = postService.getAllPosts(user.getId(), "desc");

        assertEquals(2, result.size());
        assertEquals(post.getId(), result.get(0).getId()); // Should be sorted desc
    }

    @Test
    void testGetAllPostWithUserIdAsc() {
        List<Post> posts = List.of(post, post1);
        when(postRepository.findAll()).thenReturn(posts);

        List<Post> result = postService.getAllPosts(user.getId(), "asc");

        assertEquals(2, result.size());
        assertEquals(post1.getId(), result.get(0).getId()); // Should be sorted asc
    }

    @Test
    void testGetAllPostWithoutUserId() {
        List<Post> posts = List.of(post, post1);
        when(postRepository.findAll()).thenReturn(posts);

        List<Post> result = postService.getAllPosts(null, "desc");

        assertEquals(2, result.size());
    }

    @Test
    void testGetAllPostDtoWithUserId() {
        List<Post> posts = List.of(post, post1);
        when(postRepository.findAll()).thenReturn(posts);

        List<ReadPostDto> result = postService.getAllPostsDto(user.getId(), "desc");

        assertEquals(2, result.size());
        assertNotNull(result.get(0).getTimeAgo());
        assertNotNull(result.get(0).getUserProfileName());
    }

    @Test
    void testGetPostFound() {
        when(postRepository.findById(post.getId())).thenReturn(Optional.of(post));

        Post result = postService.getPost(post.getId());

        assertNotNull(result);
        assertEquals(post.getId(), result.getId());
    }

    @Test
    void testGetPostNotFound() {
        UUID fakeId = UUID.randomUUID();
        when(postRepository.findById(fakeId)).thenReturn(Optional.empty());

        Post result = postService.getPost(fakeId);

        assertNull(result);
    }

    @Test
    void testUpdatePostSuccess() {
        when(postRepository.findById(post.getId())).thenReturn(Optional.of(post));
        when(userProfileService.getAllUserProfile()).thenReturn(List.of(user));
        when(postRepository.save(any(Post.class))).thenReturn(post);

        Post result = postService.updatePost(updatePostDto);

        assertNotNull(result);
        verify(postRepository).save(any(Post.class));
    }

    @Test
    void testUpdatePostNotFound() {
        UUID fakeId = UUID.randomUUID();
        updatePostDto.setId(fakeId);
        when(postRepository.findById(fakeId)).thenReturn(Optional.empty());

        Post result = postService.updatePost(updatePostDto);

        assertNull(result);
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testUpdatePostUserNotFound() {
        when(postRepository.findById(post.getId())).thenReturn(Optional.of(post));
        when(userProfileService.getAllUserProfile()).thenReturn(List.of());

        Post result = postService.updatePost(updatePostDto);

        assertNull(result);
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testDeletePostSuccess() {
        when(postRepository.findById(post.getId())).thenReturn(Optional.of(post));
        when(postRepository.save(any(Post.class))).thenReturn(post);

        Post result = postService.deletePost(post.getId());

        assertNotNull(result);
        verify(postRepository).save(any(Post.class));
    }

    @Test
    void testDeletePostNotFound() {
        UUID fakeId = UUID.randomUUID();
        when(postRepository.findById(fakeId)).thenReturn(Optional.empty());

        Post result = postService.deletePost(fakeId);

        assertNull(result);
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testLikePostSuccess() {
        when(postRepository.findById(post.getId())).thenReturn(Optional.of(post));
        when(userProfileService.getUserProfile(user.getId())).thenReturn(user);
        when(postRepository.save(any(Post.class))).thenReturn(post);

        Post result = postService.likedPost(post.getId(), user.getId());

        assertNotNull(result);
        verify(postRepository).save(any(Post.class));
    }

    @Test
    void testLikePostNotFound() {
        UUID fakeId = UUID.randomUUID();
        when(postRepository.findById(fakeId)).thenReturn(Optional.empty());

        Post result = postService.likedPost(fakeId, user.getId());

        assertNull(result);
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testLikePostUserNotFound() {
        UUID fakeUserId = UUID.randomUUID();
        when(postRepository.findById(post.getId())).thenReturn(Optional.of(post));
        when(userProfileService.getUserProfile(fakeUserId)).thenReturn(null);

        Post result = postService.likedPost(post.getId(), fakeUserId);

        assertNull(result);
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void testLikePostToggle() {
        // First like
        when(postRepository.findById(post.getId())).thenReturn(Optional.of(post));
        when(userProfileService.getUserProfile(user.getId())).thenReturn(user);
        when(postRepository.save(any(Post.class))).thenReturn(post);

        Post result = postService.likedPost(post.getId(), user.getId());
        assertNotNull(result);

        // Second like (should unlike)
        Post likedPost = Post.builder()
                .id(post.getId())
                .userProfileId(user.getId())
                .userProfile(user)
                .caption(post.getCaption())
                .imageUrl(post.getImageUrl())
                .likes(new ArrayList<>(List.of(user)))
                .build();

        when(postRepository.findById(post.getId())).thenReturn(Optional.of(likedPost));
        when(postRepository.save(any(Post.class))).thenReturn(likedPost);

        Post result2 = postService.likedPost(post.getId(), user.getId());
        assertNotNull(result2);
    }

    @Test
    void testConvertToReadPostDto() {
        List<Post> posts = List.of(post);
        when(postRepository.findAll()).thenReturn(posts);

        List<ReadPostDto> result = postService.getAllPostsDto(null, "desc");

        assertEquals(1, result.size());
        ReadPostDto dto = result.get(0);
        assertEquals(post.getId(), dto.getId());
        assertEquals(post.getCaption(), dto.getCaption());
        assertNotNull(dto.getTimeAgo());
        assertNotNull(dto.getUserProfileName());
        assertEquals(0, dto.getLikeCount());
    }
}
