package io.qibas.sidating_app_be.controller;

import io.qibas.sidating_app_be.model.Post;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PostControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PostController postController;

    @Autowired
    private UserProfileController userProfileController;

    private UUID existingPostId;
    private UUID fakePostId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        UUID userId = userProfileController.getAllProfiles().get(0).getId();

        Post post = new Post(
                UUID.randomUUID(),
                userId,
                "https://example.com/img.jpg",
                "Hello World Caption",
                LocalDateTime.now()
        );
        // langsung masukkan ke database in-memory di PostController
        postController.getPostDB().add(post);
        existingPostId = post.getId();
    }

    @Test
    void testGetAllPosts() throws Exception {
        mockMvc.perform(get("/posts"))
                .andExpect(status().isOk())
                .andExpect(view().name("posts/view-all"))
                .andExpect(model().attributeExists("posts"));
    }

    @Test
    void testGetPostByIdFound() throws Exception {
        mockMvc.perform(get("/posts/" + existingPostId))
                .andExpect(status().isOk())
                .andExpect(view().name("posts/detail"))
                .andExpect(model().attributeExists("post"));
    }

    @Test
    void testGetPostByIdNotFound() throws Exception {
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
                .andExpect(view().name("posts/form"))
                .andExpect(model().attribute("isEdit", false))
                .andExpect(model().attributeExists("post"))
                .andExpect(model().attributeExists("userProfiles"));
    }

    @Test
    void testCreatePost() throws Exception {
        UUID userId = userProfileController.getAllProfiles().get(0).getId();

        mockMvc.perform(post("/posts/create")
                        .param("userId", userId.toString())
                        .param("imageUrl", "https://example.com/test.jpg")
                        .param("caption", "Test Caption"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"));
    }

    @Test
    void testFormEditPostFound() throws Exception {
        mockMvc.perform(get("/posts/update/" + existingPostId))
                .andExpect(status().isOk())
                .andExpect(view().name("posts/form"))
                .andExpect(model().attribute("isEdit", true))
                .andExpect(model().attributeExists("post"))
                .andExpect(model().attributeExists("userProfiles"));
    }

    @Test
    void testFormEditPostNotFound() throws Exception {
        mockMvc.perform(get("/posts/update/" + fakePostId))
                .andExpect(status().isOk())
                .andExpect(view().name("error/404"))
                .andExpect(model().attributeExists("title"))
                .andExpect(model().attributeExists("message"));
    }

    @Test
    void testUpdatePostFound() throws Exception {
        UUID userId = userProfileController.getAllProfiles().get(0).getId();

        mockMvc.perform(post("/posts/update/" + existingPostId)
                        .param("userId", userId.toString())
                        .param("imageUrl", "https://example.com/updated.jpg")
                        .param("caption", "Updated Caption"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"));
    }

    @Test
    void testUpdatePostNotFound() throws Exception {
        UUID userId = userProfileController.getAllProfiles().get(0).getId();

        mockMvc.perform(post("/posts/update/" + fakePostId)
                        .param("userId", userId.toString())
                        .param("imageUrl", "https://example.com/fake.jpg")
                        .param("caption", "Fake Caption"))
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
        mockMvc.perform(get("/posts/delete/" + fakePostId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/posts"));
    }
}
