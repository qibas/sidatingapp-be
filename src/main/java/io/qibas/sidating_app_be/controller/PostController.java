package io.qibas.sidating_app_be.controller;

import io.qibas.sidating_app_be.dto.post.CreatePostDto;
import io.qibas.sidating_app_be.dto.post.ReadPostDto;
import io.qibas.sidating_app_be.dto.post.UpdatePostDto;
import io.qibas.sidating_app_be.model.Post;
import io.qibas.sidating_app_be.service.PostService;
import io.qibas.sidating_app_be.service.UserProfileService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/posts")
public class PostController {

    @Autowired
    private PostService postService;

    @Autowired
    private UserProfileService userProfileService;

    @GetMapping({"", "/"})
    public String viewAllPosts(@RequestParam(required = false) UUID userProfileId,
                               @RequestParam(defaultValue = "desc") String sort,
                               Model model) {
        List<ReadPostDto> filteredPosts = postService.getAllPostsDto(userProfileId, sort); 
        model.addAttribute("posts", filteredPosts);
        model.addAttribute("userProfiles", userProfileService.getAllUserProfile()); 
        model.addAttribute("selectedUser", userProfileId);
        model.addAttribute("selectedSort", sort);
        return "posts/view-all";
    }

    @GetMapping("/{id}")
    public String viewPost(@PathVariable UUID id, Model model) {
        ReadPostDto postDto = postService.getPostDto(id); 
        if (postDto == null) {
            model.addAttribute("title", "Post Not Found");
            model.addAttribute("message", "Post with ID " + id + " not found.");
            return "error/404";
        }
        model.addAttribute("post", postDto);
        model.addAttribute("userProfiles", userProfileService.getAllUserProfile()); 
        return "posts/detail";
    }

    @GetMapping("/create")
    public String createPostForm(Model model) {
        model.addAttribute("createPostDto", new CreatePostDto()); 
        model.addAttribute("userProfiles", userProfileService.getAllUserProfile());
        model.addAttribute("isEdit", false);
        return "posts/form";
    }

    @PostMapping("/create")
    public String createPost(@Valid @ModelAttribute CreatePostDto createPostDto, RedirectAttributes redirectAttributes) {
        Post newPost = postService.createPost(createPostDto);
        if (newPost == null) {
            redirectAttributes.addFlashAttribute("message", "Failed create new post");
            return "redirect:/posts";
        }
        redirectAttributes.addFlashAttribute("message", "Successfully create new post");
        return "redirect:/posts";
    }

    @GetMapping("/update/{id}")
    public String updatePostForm(@PathVariable UUID id, Model model) {
        Post post = postService.getPost(id);
        if (post == null) {
            model.addAttribute("title", "Post Not Found");
            model.addAttribute("message", "Post with ID " + id + " not found.");
            return "error/404";
        }
        
        
        UpdatePostDto updatePostDto = UpdatePostDto.builder()
                .id(post.getId())
                .userProfileId(post.getUserProfileId())
                .imageUrl(post.getImageUrl())
                .caption(post.getCaption())
                .build();
                
        model.addAttribute("updatePostDto", updatePostDto); 
        model.addAttribute("userProfiles", userProfileService.getAllUserProfile());
        model.addAttribute("postId", id);
        model.addAttribute("isEdit", true);
        return "posts/form";
    }

    @PostMapping("/update/{id}")
    public String updatePost(@PathVariable UUID id,
                             @Valid @ModelAttribute UpdatePostDto updatePostDto,
                             RedirectAttributes redirectAttributes) {
        updatePostDto.setId(id); 
        Post updatedPost = postService.updatePost(updatePostDto);
        if (updatedPost == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Post with ID " + id + " not found.");
            return "redirect:/posts";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Successfully update post with ID " + id);
        return "redirect:/posts";
    }

    @PostMapping("/delete/{id}")
    public String deletePost(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        Post removedPost = postService.deletePost(id);
        if (removedPost != null) {
            redirectAttributes.addFlashAttribute("successMessage", "Successfully delete post with ID " + id);
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Post with ID " + id + " not found.");
        }
        return "redirect:/posts";
    }

    @PostMapping("/like/{id}")
    public String likePost(@PathVariable UUID id, @RequestParam UUID userProfileId, RedirectAttributes redirectAttributes) {
        Post likedPost = postService.likedPost(id, userProfileId);
        if (likedPost == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to like the post. Post or User not found.");
        } else {
            redirectAttributes.addFlashAttribute("successMessage", "Successfully liked the post.");
        }
        
        return "redirect:/posts/" + id;
    }
}
