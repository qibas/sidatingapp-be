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
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.List;
import java.util.UUID;
import static org.mockito.ArgumentMatchers.any;
import static org.hamcrest.Matchers.*;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import org.mockito.ArgumentMatchers;

import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PostControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PostService postService;

    @MockBean
    private UserProfileService userProfileService;

    private UUID existingUserId;
    private UUID fakeUserId = UUID.randomUUID();
    private UUID existingPostId;
    private Post post;
    private UserProfile user;

    @BeforeEach
    void setUp() {
        existingUserId = UUID.randomUUID();
        existingPostId = UUID.randomUUID();

        user = UserProfile.builder()
                .id(existingUserId)
                .name("Muhammad Hafiz")
                .nickname("Hafiz")
                .birthdate(LocalDate.of(2004, 8, 16))
                .hobbies("Coding")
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
                .userProfile(user)
                .userProfileId(existingUserId)
                .caption("Initial Post")
                .imageUrl("https://example.com/image.jpg")
                .createdAt(LocalDateTime.now())
                .build();

        List<UserProfile> profiles = List.of(user);
        List<Post> posts = List.of(post);

        ReadPostDto readPost = ReadPostDto.builder()
                .id(existingPostId)
                .userProfileId(existingUserId)
                .userProfileName(user.getName())
                .imageUrl(post.getImageUrl())
                .caption(post.getCaption())
                .likeCount(0)
                .build();
        List<ReadPostDto> readPosts = List.of(readPost);

        when(userProfileService.getAllUserProfile()).thenReturn(profiles);
        when(userProfileService.getUserProfile(existingUserId)).thenReturn(user);
        when(postService.getAllPosts(any(), anyString())).thenReturn(posts);
        when(postService.getPost(ArgumentMatchers.any(UUID.class))).thenAnswer(invocation -> {
            UUID id = invocation.getArgument(0);
            if (id.equals(existingPostId)) return post;
            return null;
        });
        
        when(postService.getAllPostsDto(eq(existingUserId), anyString())).thenReturn(readPosts);
        when(postService.getAllPostsDto(any(), anyString())).thenReturn(readPosts);
        when(postService.createPost(ArgumentMatchers.any(CreatePostDto.class))).thenReturn(post);
        when(postService.updatePost(ArgumentMatchers.any(UpdatePostDto.class))).thenReturn(post);
        when(postService.deletePost(existingPostId)).thenReturn(post);
        when(postService.likedPost(eq(existingPostId), eq(existingUserId))).thenReturn(post);
        when(postService.likedPost(eq(existingPostId), eq(fakeUserId))).thenReturn(null);
        
        when(postService.createPost(argThat(dto -> fakeUserId.equals(dto.getUserProfileId())))).thenReturn(null);
        when(postService.updatePost(argThat(dto -> fakeUserId.equals(dto.getUserProfileId())))).thenReturn(null);
    }

    @Test
    void testGetAllPosts() throws Exception {
        mockMvc.perform(get("/posts").param("userId", existingUserId.toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("post/view-all"))
                .andExpect(model().attributeExists("posts"))
                .andExpect(model().attribute("posts", hasSize(1)))
                .andExpect(model().attributeExists("userProfiles"))
                .andExpect(model().attributeExists("selectedUser"))
                .andExpect(model().attributeExists("selectedSort"));
    }

    @Test
    void testGetAllPostsWithoutUserId() throws Exception {
        mockMvc.perform(get("/posts"))
                .andExpect(status().isOk())
                .andExpect(view().name("post/view-all"))
                .andExpect(model().attributeExists("posts"))
                .andExpect(model().attributeExists("userProfiles"))
                .andExpect(model().attributeExists("selectedUser"))
                .andExpect(model().attributeExists("selectedSort"));
    }

    @Test
    void testGetPostByIdFound() throws Exception {
        mockMvc.perform(get("/posts/" + existingPostId))
                .andExpect(status().isOk())
                .andExpect(view().name("post/detail"))
                .andExpect(model().attributeExists("post"));
    }

    @Test
    void testGetPostByIdNotFound() throws Exception {
        UUID fakePostId = UUID.randomUUID();
        mockMvc.perform(get("/posts/" + fakePostId))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"))
                .andExpect(model().attributeExists("title"))
                .andExpect(model().attributeExists("message"));
    }

    @Test
    void testFormCreatePost() throws Exception {
        mockMvc.perform(get("/posts/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("post/form"))
                .andExpect(model().attribute("isEdit", false))
                .andExpect(model().attributeExists("post"))
                .andExpect(model().attributeExists("userProfiles"));
    }

    @Test
    void testCreatePostSuccess() throws Exception {
        mockMvc.perform(post("/posts/create")
                        .param("userProfileId", existingUserId.toString())
                        .param("caption", "Test Post")
                        .param("imageUrl", "https://example.com/image.jpg"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"));
    }

    @Test
    void testCreatePostWithValidationErrors() throws Exception {
        mockMvc.perform(post("/posts/create")
                        .param("userProfileId", existingUserId.toString())
                        .param("caption", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts/create"));
    }

    @Test
    void testGetAllPostsSortedDesc() throws Exception {
        mockMvc.perform(get("/posts").param("userId", existingUserId.toString()).param("sort", "desc"))
                .andExpect(status().isOk())
                .andExpect(view().name("post/view-all"))
                .andExpect(model().attributeExists("posts"))
                .andExpect(model().attributeExists("userProfiles"))
                .andExpect(model().attributeExists("selectedUser"))
                .andExpect(model().attributeExists("selectedSort"));
    }

    @Test
    void testGetAllPostsSortedAsc() throws Exception {
        mockMvc.perform(get("/posts").param("userId", existingUserId.toString()).param("sort", "asc"))
                .andExpect(status().isOk())
                .andExpect(view().name("post/view-all"))
                .andExpect(model().attributeExists("posts"))
                .andExpect(model().attributeExists("userProfiles"))
                .andExpect(model().attributeExists("selectedUser"))
                .andExpect(model().attributeExists("selectedSort"));
    }

    @Test
    void testCreatePostFail() throws Exception {
        mockMvc.perform(post("/posts/create")
                        .param("userProfileId", fakeUserId.toString())
                        .param("caption", "Invalid Post")
                        .param("imageUrl", "https://example.com/image.jpg"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"));
    }

    @Test
    void testFormUpdatePostFound() throws Exception {
        mockMvc.perform(get("/posts/update/" + existingPostId))
                .andExpect(status().isOk())
                .andExpect(view().name("post/form"))
                .andExpect(model().attribute("isEdit", true))
                .andExpect(model().attributeExists("post"))
                .andExpect(model().attributeExists("userProfiles"))
                .andExpect(model().attribute("postId", existingPostId));
    }

    @Test
    void testFormUpdatePostNotFound() throws Exception {
        UUID fakePostId = UUID.randomUUID();
        mockMvc.perform(get("/posts/update/" + fakePostId))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"))
                .andExpect(model().attributeExists("title"))
                .andExpect(model().attributeExists("message"));
    }

    @Test
    void testUpdatePostSuccess() throws Exception {
        mockMvc.perform(put("/posts/update/" + existingPostId)
                        .param("userProfileId", existingUserId.toString())
                        .param("caption", "Updated Post")
                        .param("imageUrl", "https://example.com/updated.jpg"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"));
    }

    @Test
    void testUpdatePostWithValidationErrors() throws Exception {
        mockMvc.perform(put("/posts/update/" + existingPostId)
                        .param("userProfileId", existingUserId.toString())
                        .param("caption", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts/update/" + existingPostId));
    }

    @Test
    void testUpdatePostFail() throws Exception {
        mockMvc.perform(put("/posts/update/" + existingPostId)
                        .param("userProfileId", fakeUserId.toString())
                        .param("caption", "Invalid Update")
                        .param("imageUrl", "https://example.com/image.jpg"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"));
    }

    @Test
    void testDeletePostFound() throws Exception {
        mockMvc.perform(get("/posts/delete/" + existingPostId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"));
    }

    @Test
    void testDeletePostNotFound() throws Exception {
        UUID fakePostId = UUID.randomUUID();
        mockMvc.perform(get("/posts/delete/" + fakePostId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"));
    }

    @Test
    void testLikePostSuccess() throws Exception {
        mockMvc.perform(post("/posts/" + existingPostId + "/like")
                        .param("userId", existingUserId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts/" + existingPostId));
    }

    @Test
    void testLikePostFail() throws Exception {
        mockMvc.perform(post("/posts/" + existingPostId + "/like")
                        .param("userId", fakeUserId.toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts/" + existingPostId));
    }
}
