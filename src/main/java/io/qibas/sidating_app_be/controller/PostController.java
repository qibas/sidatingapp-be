package io.qibas.sidating_app_be.controller;

import io.qibas.sidating_app_be.model.Post;
import io.qibas.sidating_app_be.model.UserProfile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.*;

@Controller
@RequestMapping("/posts")
public class PostController {
    private final List<Post> postDB = new ArrayList<>();
    private final UserProfileController userProfileController;

    // Dependency Injection untuk akses userProfileDB
    public PostController(UserProfileController userProfileController) {
        this.userProfileController = userProfileController;
    }

    public List<Post> getPostDB() {
        return postDB;
    }
    // GET /posts → tampil semua post
    @GetMapping
    public String getAllPosts(@RequestParam(required = false) UUID userId, Model model) {
        List<Post> filteredPosts = new ArrayList<>(postDB);

        if (userId != null) {
            filteredPosts = postDB.stream()
                    .filter(post -> post.getUserId().equals(userId))
                    .toList();
        }

        model.addAttribute("posts", filteredPosts);
        return "posts/view-all";
    }

    // GET /posts/{id} → detail post
    @GetMapping("/{id}")
    public String getPostById(@PathVariable UUID id, Model model) {
        Optional<Post> postOpt = postDB.stream()
                .filter(post -> post.getId().equals(id))
                .findFirst();

        if (postOpt.isEmpty()) {
            model.addAttribute("title", "Post Not Found");
            model.addAttribute("message", "Post with ID = " + id + " not found.");
            return "error/404";
        }

        model.addAttribute("post", postOpt.get());
        return "posts/detail";
    }

    // GET /posts/create → form tambah post
    @GetMapping("/create")
    public String formCreatePost(Model model) {
        model.addAttribute("post", new Post());
        model.addAttribute("isEdit", false);

        // dropdown user → ambil dari userProfileDB
        List<UserProfile> allProfiles = userProfileController.getAllProfiles();
        model.addAttribute("userProfiles", allProfiles);

        return "posts/form";
    }

    // POST /posts/create → simpan post baru
    @PostMapping("/create")
    public String createPost(@ModelAttribute Post post,
                             RedirectAttributes redirectAttributes) {
        post.setId(UUID.randomUUID());
        post.setCreatedAt(LocalDateTime.now());
        postDB.add(post);

        redirectAttributes.addFlashAttribute("successMessage",
                "Successfully create new post with ID = " + post.getId());
        return "redirect:/posts";
    }

    // GET /posts/update/{id} → form edit
    @GetMapping("/update/{id}")
    public String formEditPost(@PathVariable UUID id, Model model) {
        Optional<Post> postOpt = postDB.stream()
                .filter(post -> post.getId().equals(id))
                .findFirst();

        if (postOpt.isEmpty()) {
            model.addAttribute("title", "Post Not Found");
            model.addAttribute("message", "Post with ID = " + id + " not found.");
            return "error/404";
        }

        model.addAttribute("isEdit", true);
        model.addAttribute("post", postOpt.get());

        // dropdown user tetap muncul
        model.addAttribute("userProfiles", userProfileController.getAllProfiles());

        return "posts/form";
    }

    // POST /posts/update/{id} → update data
    @PostMapping("/update/{id}")
    public String updatePost(@PathVariable UUID id,
                             @ModelAttribute Post updatedPost,
                             RedirectAttributes redirectAttributes) {
        for (int i = 0; i < postDB.size(); i++) {
            if (postDB.get(i).getId().equals(id)) {
                updatedPost.setId(id);
                updatedPost.setCreatedAt(postDB.get(i).getCreatedAt()); // jangan hilangkan createdAt
                postDB.set(i, updatedPost);

                redirectAttributes.addFlashAttribute("successMessage",
                        "Successfully update post with ID = " + id);
                break;
            }
        }
        return "redirect:/posts";
    }

    // DELETE /posts/delete/{id} → hapus data
    @GetMapping("/delete/{id}")
    public String deletePost(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        boolean removed = postDB.removeIf(post -> post.getId().equals(id));

        if (removed) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Successfully delete post with ID = " + id);
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Post with ID = " + id + " not found.");
        }

        return "redirect:/posts";
    }
}
