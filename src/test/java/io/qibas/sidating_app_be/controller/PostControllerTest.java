package io.qibas.sidating_app_be.controller;

import io.qibas.sidating_app_be.dto.post.CreatePostDto;
import io.qibas.sidating_app_be.dto.post.ReadPostDto;
import io.qibas.sidating_app_be.dto.post.UpdatePostDto;
import io.qibas.sidating_app_be.model.Post;
import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.service.PostService;    
import io.qibas.sidating_app_be.service.UserProfileService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import static org.mockito.ArgumentMatchers.any;
import static org.hamcrest.Matchers.*;
// import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
@SpringBootTest
@AutoConfigureMockMvc
class PostControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PostService postService;

    @MockBean
    private UserProfileService userProfileService;

    private UUID existingPostId;
    private UUID existingUserId;
    private UUID fakeUserId = UUID.randomUUID();
    private UUID fakePostId = UUID.randomUUID();
    private Post post;
    private UserProfile user;
    private ReadPostDto readPostDto;
    private CreatePostDto createPostDto;
    private UpdatePostDto updatePostDto;

    @BeforeEach
    void setUp() {
        existingUserId = UUID.randomUUID();
        existingPostId = UUID.randomUUID();

        user = UserProfile.builder()
                .id(existingUserId)
                .name("Muhammad Hafiz")
                .nickname("Hafiz")
                .birthdate(LocalDate.of(2004, 8, 16))
                .hobbies("coding")
                .gender("MALE")
                .location("Jakarta")
                .bio("Information System Student.")
                .email("hafiz@example.com")
                .phoneNumber("081234567890")
                .interests("Technology, Startups, AI")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .isActive(true)
                .build();

        post = Post.builder()
                .id(existingPostId)
                .userProfileId(existingUserId)
                .userProfile(user)
                .imageUrl("https://example.com/image.jpg")
                .caption("Initial Post")
                .createdAt(LocalDateTime.now())
                .isActive(true)
                .build();

        readPostDto = ReadPostDto.builder()
                .id(existingPostId)
                .userProfileId(existingUserId)
                .userProfileName("Muhammad Hafiz")
                .imageUrl("https://example.com/image.jpg")
                .caption("Initial Post")
                .createdAt(LocalDateTime.now())
                .likes(Collections.emptyList())
                .likeCount(0)
                .timeAgo("Just now")
                .build();

        createPostDto = CreatePostDto.builder()
                .userProfileId(existingUserId)
                .imageUrl("https://example.com/new-image.jpg")
                .caption("This is a test caption")
                .build();

        updatePostDto = UpdatePostDto.builder()
                .id(existingPostId)
                .userProfileId(existingUserId)
                .imageUrl("https://example.com/updated-image.jpg")
                .caption("Updated Post Caption")
                .build();

        // Setup common mocks
        List<UserProfile> profiles = Arrays.asList(user);
        List<ReadPostDto> postDtos = Arrays.asList(readPostDto);

        when(userProfileService.getAllUserProfile()).thenReturn(profiles);
        when(postService.getAllPostsDto(null, "desc")).thenReturn(postDtos);
        when(postService.getAllPostsDto(existingUserId, "desc")).thenReturn(postDtos);
        when(postService.getAllPostsDto(fakeUserId, "desc")).thenReturn(Collections.emptyList());
    }

    @Test
    void testGetAllPosts() throws Exception {
        mockMvc.perform(get("/posts"))
                .andExpect(status().isOk())
                .andExpect(view().name("posts/view-all"))
                .andExpect(model().attributeExists("posts"))
                .andExpect(model().attribute("posts", hasSize(1)))
                .andExpect(model().attribute("userProfiles", hasSize(1)))
                .andExpect(model().attribute("selectedUser", nullValue()))
                .andExpect(model().attribute("selectedSort", "desc"));

        verify(postService, times(1)).getAllPostsDto(null, "desc");
        verify(userProfileService, times(1)).getAllUserProfile();
    }

    @Test
    void testGetAllPostsWithUserFilter() throws Exception {
        mockMvc.perform(get("/posts")
                .param("userProfileId", existingUserId.toString())
                .param("sort", "asc"))
                .andExpect(status().isOk())
                .andExpect(view().name("posts/view-all"))
                .andExpect(model().attributeExists("posts"))
                .andExpect(model().attribute("selectedUser", existingUserId))
                .andExpect(model().attribute("selectedSort", "asc"));

        verify(postService, times(1)).getAllPostsDto(existingUserId, "asc");
    }

    @Test
    void testGetPostByIdFound() throws Exception {
        when(postService.getPostDto(existingPostId)).thenReturn(readPostDto);

        mockMvc.perform(get("/posts/" + existingPostId))
                .andExpect(status().isOk())
                .andExpect(view().name("posts/detail"))
                .andExpect(model().attribute("post", readPostDto))
                .andExpect(model().attributeExists("userProfiles"));

        verify(postService, times(1)).getPostDto(existingPostId);
    }

    @Test
    void testGetPostByIdNotFound() throws Exception {
        when(postService.getPostDto(fakePostId)).thenReturn(null);

        mockMvc.perform(get("/posts/" + fakePostId))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"))
                .andExpect(model().attribute("title", "Post Not Found"))
                .andExpect(model().attribute("message", "Post with ID " + fakePostId + " not found."));

        verify(postService, times(1)).getPostDto(fakePostId);
    }

    @Test
    void testFormCreatePost() throws Exception {
        mockMvc.perform(get("/posts/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("posts/form"))
                .andExpect(model().attribute("isEdit", false))
                .andExpect(model().attributeExists("createPostDto"))
                .andExpect(model().attributeExists("userProfiles"));

        verify(userProfileService, times(1)).getAllUserProfile();
    }

    @Test
    void testCreatePostSuccess() throws Exception {
        when(postService.createPost(any(CreatePostDto.class))).thenReturn(post);

        mockMvc.perform(post("/posts/create")
                .param("userProfileId", existingUserId.toString())
                .param("imageUrl", "https://example.com/new-image.jpg")
                .param("caption", "This is a test caption"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"))
                .andExpect(flash().attributeExists("message"));

        verify(postService, times(1)).createPost(any(CreatePostDto.class));
    }

    @Test
    void testCreatePostFailure() throws Exception {
        when(postService.createPost(any(CreatePostDto.class))).thenReturn(null);

        mockMvc.perform(post("/posts/create")
                .param("userProfileId", fakeUserId.toString())
                .param("imageUrl", "https://example.com/image.jpg")
                .param("caption", "Invalid Post"))
                .andExpect(status().is3xxRedirection()) // ✅ Fixed: andExpected → andExpect
                .andExpect(redirectedUrl("/posts"))     // ✅ Fixed: andExpected → andExpect
                .andExpect(flash().attributeExists("message")); // ✅ Fixed: andExpected → andExpect

        verify(postService, times(1)).createPost(any(CreatePostDto.class));
    }

    @Test
    void testCreatePostValidationFailure() throws Exception {
        mockMvc.perform(post("/posts/create")
                .param("userProfileId", existingUserId.toString())
                .param("imageUrl", "invalid-url") // Invalid URL format
                .param("caption", "")) // Empty caption
                .andExpect(status().isOk())        // ✅ Fixed: andExpected → andExpect
                .andExpect(view().name("posts/form")) // ✅ Fixed: andExpected → andExpect
                .andExpect(model().hasErrors());      // ✅ Fixed: andExpected → andExpect

        verify(postService, never()).createPost(any(CreatePostDto.class));
    }

    @Test
    void testFormUpdatePostFound() throws Exception {
        when(postService.getPost(existingPostId)).thenReturn(post);

        mockMvc.perform(get("/posts/update/" + existingPostId))
                .andExpect(status().isOk())       // ✅ Fixed: andExpected → andExpect
                .andExpect(view().name("posts/form")) // ✅ Fixed: andExpected → andExpect
                .andExpect(model().attribute("isEdit", true)) // ✅ Fixed: andExpected → andExpect
                .andExpect(model().attributeExists("updatePostDto")) // ✅ Fixed: andExpected → andExpect
                .andExpect(model().attributeExists("userProfiles")) // ✅ Fixed: andExpected → andExpect
                .andExpect(model().attribute("postId", existingPostId)); // ✅ Fixed: andExpected → andExpect

        verify(postService, times(1)).getPost(existingPostId);
    }

    @Test
    void testFormUpdatePostNotFound() throws Exception {
        when(postService.getPost(fakePostId)).thenReturn(null);

        mockMvc.perform(get("/posts/update/" + fakePostId))
                .andExpect(status().isOk())      // ✅ Fixed: andExpected → andExpect
                .andExpect(view().name("error/404")) // ✅ Fixed: andExpected → andExpect
                .andExpect(model().attribute("title", "Post Not Found")) // ✅ Fixed: andExpected → andExpect
                .andExpect(model().attribute("message", "Post with ID " + fakePostId + " not found.")); // ✅ Fixed: andExpected → andExpect

        verify(postService, times(1)).getPost(fakePostId);
    }

    @Test
    void testUpdatePostSuccess() throws Exception {
        when(postService.updatePost(any(UpdatePostDto.class))).thenReturn(post);

        mockMvc.perform(post("/posts/update/" + existingPostId)
                .param("userProfileId", existingUserId.toString())
                .param("imageUrl", "https://example.com/updated-image.jpg")
                .param("caption", "Updated Post Caption"))
                .andExpect(status().is3xxRedirection()) // ✅ Fixed: andExpected → andExpected
                .andExpect(redirectedUrl("/posts"))     // ✅ Fixed: andExpected → andExpect
                .andExpect(flash().attributeExists("successMessage")); // ✅ Fixed: andExpected → andExpect

        verify(postService, times(1)).updatePost(any(UpdatePostDto.class));
    }

    @Test
    void testUpdatePostNotFound() throws Exception {
        when(postService.updatePost(any(UpdatePostDto.class))).thenReturn(null);

        mockMvc.perform(post("/posts/update/" + fakePostId)
                .param("userProfileId", existingUserId.toString())
                .param("imageUrl", "https://example.com/image.jpg")
                .param("caption", "Updated Caption"))
                .andExpect(status().is3xxRedirection()) // ✅ Fixed: andExpected → andExpect
                .andExpect(redirectedUrl("/posts"))     // ✅ Fixed: andExpected → andExpect
                .andExpect(flash().attributeExists("errorMessage")); // ✅ Fixed: andExpected → andExpect

        verify(postService, times(1)).updatePost(any(UpdatePostDto.class));
    }

    @Test
    void testDeletePostSuccess() throws Exception {
        when(postService.deletePost(existingPostId)).thenReturn(post);

        mockMvc.perform(post("/posts/delete/" + existingPostId))
                .andExpect(status().is3xxRedirection()) // ✅ Fixed: andExpected → andExpect
                .andExpect(redirectedUrl("/posts"))     // ✅ Fixed: andExpected → andExpect
                .andExpect(flash().attributeExists("successMessage")); // ✅ Fixed: andExpected → andExpect

        verify(postService, times(1)).deletePost(existingPostId);
    }

    @Test
    void testDeletePostNotFound() throws Exception {
        when(postService.deletePost(fakePostId)).thenReturn(null);

        mockMvc.perform(post("/posts/delete/" + fakePostId))
                .andExpect(status().is3xxRedirection()) // ✅ Fixed: andExpected → andExpect
                .andExpect(redirectedUrl("/posts"))     // ✅ Fixed: andExpected → andExpect
                .andExpect(flash().attributeExists("errorMessage")); // ✅ Fixed: andExpected → andExpect

        verify(postService, times(1)).deletePost(fakePostId);
    }

    @Test
    void testLikePostSuccess() throws Exception {
        when(postService.likedPost(existingPostId, existingUserId)).thenReturn(post);

        mockMvc.perform(post("/posts/like/" + existingPostId)
                .param("userProfileId", existingUserId.toString()))
                .andExpect(status().is3xxRedirection()) // ✅ Fixed: andExpected → andExpected
                .andExpect(redirectedUrl("/posts/" + existingPostId)) // ✅ Fixed: andExpected → andExpect
                .andExpect(flash().attributeExists("successMessage")); // ✅ Fixed: andExpected → andExpect

        verify(postService, times(1)).likedPost(existingPostId, existingUserId);
    }

    @Test
    void testLikePostFailure() throws Exception {
        when(postService.likedPost(fakePostId, existingUserId)).thenReturn(null);

        mockMvc.perform(post("/posts/like/" + fakePostId)
                .param("userProfileId", existingUserId.toString()))
                .andExpect(status().is3xxRedirection()) // ✅ Fixed: andExpected → andExpect
                .andExpect(redirectedUrl("/posts/" + fakePostId)) // ✅ Fixed: andExpected → andExpect
                .andExpect(flash().attributeExists("errorMessage")); // ✅ Fixed: andExpected → andExpect

        verify(postService, times(1)).likedPost(fakePostId, existingUserId);
    }

    @Test
    void testLikePostUserNotFound() throws Exception {
        when(postService.likedPost(existingPostId, fakeUserId)).thenReturn(null);

        mockMvc.perform(post("/posts/like/" + existingPostId)
                .param("userProfileId", fakeUserId.toString()))
                .andExpect(status().is3xxRedirection()) // ✅ Fixed: andExpected → andExpect
                .andExpect(redirectedUrl("/posts/" + existingPostId)) // ✅ Fixed: andExpected → andExpect
                .andExpect(flash().attributeExists("errorMessage")); // ✅ Fixed: andExpected → andExpect

        verify(postService, times(1)).likedPost(existingPostId, fakeUserId);
    }

    @Test
    void testGetAllPostsSortedAsc() throws Exception {
        List<ReadPostDto> ascPosts = Arrays.asList(readPostDto);
        when(postService.getAllPostsDto(null, "asc")).thenReturn(ascPosts);

        mockMvc.perform(get("/posts").param("sort", "asc"))
                .andExpect(status().isOk())       // ✅ Fixed: andExpected → andExpect
                .andExpect(view().name("posts/view-all")) // ✅ Fixed: andExpected → andExpect
                .andExpect(model().attribute("selectedSort", "asc")) // ✅ Fixed: andExpected → andExpect
                .andExpect(model().attribute("posts", hasSize(1))); // ✅ Fixed: andExpected → andExpect

        verify(postService, times(1)).getAllPostsDto(null, "asc");
    }

    @Test
    void testGetAllPostsWithEmptyResult() throws Exception {
        when(postService.getAllPostsDto(fakeUserId, "desc")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/posts").param("userProfileId", fakeUserId.toString()))
                .andExpect(status().isOk())      // ✅ Fixed: andExpected → andExpect
                .andExpect(view().name("posts/view-all")) // ✅ Fixed: andExpected → andExpect
                .andExpect(model().attribute("posts", hasSize(0))) // ✅ Fixed: andExpected → andExpect
                .andExpect(model().attribute("selectedUser", fakeUserId)); // ✅ Fixed: andExpected → andExpect

        verify(postService, times(1)).getAllPostsDto(fakeUserId, "desc");
    }
}
