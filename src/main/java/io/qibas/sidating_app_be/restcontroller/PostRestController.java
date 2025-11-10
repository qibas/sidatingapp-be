package io.qibas.sidating_app_be.restcontroller;

import io.qibas.sidating_app_be.restdto.request.post.CreatePostRequestDto;
import io.qibas.sidating_app_be.restdto.request.post.DeletePostDto;
import io.qibas.sidating_app_be.restdto.request.post.UpdatePostRequestDto;
import io.qibas.sidating_app_be.restdto.request.post.LikePostDto;
import io.qibas.sidating_app_be.restdto.response.BaseResponseDTO;
import io.qibas.sidating_app_be.restdto.response.post.PostResponseDTO;
import io.qibas.sidating_app_be.restservice.PostRestService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

// import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import io.qibas.sidating_app_be.repository.UserProfileRepository;
import io.qibas.sidating_app_be.model.UserProfile;


@RestController
@RequestMapping("/api/posts")
@CrossOrigin(origins = "http://localhost:5173")
public class PostRestController {

    @Autowired
    private PostRestService postRestService;

    @Autowired
    private UserProfileRepository userProfileRepository;

    // ✅ Get All
    @GetMapping()
    public ResponseEntity<BaseResponseDTO<List<PostResponseDTO>>> getAllPost(
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) String date) {

        BaseResponseDTO<List<PostResponseDTO>> response = new BaseResponseDTO<>();
        List<PostResponseDTO> posts;

        if (userId != null && date != null) {
            posts = postRestService.getPostByUserIdAndDate(userId, date);
        } else if (userId != null) {
            posts = postRestService.getPostByUserId(userId);
        } else if (date != null) {
            posts = postRestService.getPostByDate(date);
        } else {
            posts = postRestService.getAllPosts();
        }

        response.setStatus(HttpStatus.OK.value());
        response.setMessage("Posts retrieved successfully");
        response.setTimestamp(new Date());
        response.setData(posts);

        return ResponseEntity.ok(response);
    }

    // ✅ Get Detail
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDTO<PostResponseDTO>> getPostDetail(@PathVariable UUID id) {
        BaseResponseDTO<PostResponseDTO> response = new BaseResponseDTO<>();

        try {
            PostResponseDTO post = postRestService.getPostById(id);

            if (post == null) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                response.setMessage("Post with id " + id + " not found");
                response.setTimestamp(new Date());
                response.setData(null);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Post retrieved successfully");
            response.setTimestamp(new Date());
            response.setData(post);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to retrieve post: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // ✅ Create
    @PostMapping("/create")
    public ResponseEntity<BaseResponseDTO<PostResponseDTO>> createPost(
            @Valid @RequestBody CreatePostRequestDto createPostRequestDto,
            BindingResult bindingResult) {

        BaseResponseDTO<PostResponseDTO> response = new BaseResponseDTO<>();

        if (bindingResult.hasErrors()) {
            String errorMessages = bindingResult.getFieldErrors().stream()
                    .map(error -> error.getField() + " is " + error.getDefaultMessage())
                    .collect(Collectors.joining("; "));

            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage(errorMessages);
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.badRequest().body(response);
        }

        try {
            PostResponseDTO createdPost = postRestService.createPost(createPostRequestDto);

            if (createdPost == null) {
                response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
                response.setMessage("Failed to create post: User with id " +
                        createPostRequestDto.getUserProfileId() + " not found");
                response.setTimestamp(new Date());
                response.setData(null);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }

            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Post created successfully");
            response.setTimestamp(new Date());
            response.setData(createdPost);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to create post: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // ✅ Update
    @PutMapping("/update")
    public ResponseEntity<BaseResponseDTO<PostResponseDTO>> updatePost(
            @Valid @RequestBody UpdatePostRequestDto updatePostRequestDto,
            BindingResult bindingResult) {

        BaseResponseDTO<PostResponseDTO> response = new BaseResponseDTO<>();

        if (bindingResult.hasErrors()) {
            String errorMessages = bindingResult.getFieldErrors().stream()
                    .map(error -> error.getField() + " is " + error.getDefaultMessage())
                    .collect(Collectors.joining("; "));

            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage(errorMessages);
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.badRequest().body(response);
        }

        try {
            PostResponseDTO updatedPost = postRestService.updatePost(updatePostRequestDto);

            if (updatedPost == null) {
                response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
                response.setMessage("Failed to update post: Post with id " +
                        updatePostRequestDto.getId() + " not found");
                response.setTimestamp(new Date());
                response.setData(null);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }

            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Post updated successfully");
            response.setTimestamp(new Date());
            response.setData(updatedPost);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to update post: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // ✅ Delete
    @DeleteMapping("/delete")
    public ResponseEntity<BaseResponseDTO<Void>> deletePost(
            @Valid @RequestBody DeletePostDto deletePostDto,
            BindingResult bindingResult) {

        BaseResponseDTO<Void> response = new BaseResponseDTO<>();

        if (bindingResult.hasErrors()) {
            String errorMessages = bindingResult.getFieldErrors().stream()
                    .map(error -> "Post ID is " + error.getDefaultMessage())
                    .collect(Collectors.joining("; "));

            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage(errorMessages);
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.badRequest().body(response);
        }

        try {
            PostResponseDTO deletedPost = postRestService.deletePost(deletePostDto);

            if (deletedPost == null) {
                response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
                response.setMessage("Failed to delete post: Post with id " +
                        deletePostDto.getId() + " not found");
                response.setTimestamp(new Date());
                response.setData(null);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }

            response.setStatus(HttpStatus.OK.value());
            response.setMessage("Post with id " + deletePostDto.getId() + " deleted successfully");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to delete post: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

  
    @PostMapping("/like")
    public ResponseEntity<BaseResponseDTO<Void>> likePost(
            @Valid @RequestBody LikePostDto likePostDto,
            BindingResult bindingResult) {

        BaseResponseDTO<Void> response = new BaseResponseDTO<>();

        if (bindingResult.hasErrors()) {
            String errorMessages = bindingResult.getFieldErrors().stream()
                    .map(error -> error.getField() + " is " + error.getDefaultMessage())
                    .collect(Collectors.joining("; "));

            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setMessage(errorMessages);
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.badRequest().body(response);
        }

        try {
            PostResponseDTO likedPost = postRestService.likePost(likePostDto);

            if (likedPost == null) {
                response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
                response.setMessage("Failed to like post: Post or User not found");
                response.setTimestamp(new Date());
                response.setData(null);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }

            UserProfile user = userProfileRepository.findById(likePostDto.getUserProfileId()).orElse(null);
            boolean isLiked = likedPost.getLikes().stream()
                    .anyMatch(username -> user != null && username.equals(user.getNickname()));

            response.setStatus(HttpStatus.OK.value());
            response.setMessage(isLiked ? "Post liked successfully" : "Post unliked successfully");
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setMessage("Failed to process like: " + e.getMessage());
            response.setTimestamp(new Date());
            response.setData(null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }



    @GetMapping("/count")
    public ResponseEntity<BaseResponseDTO<Integer>> count() {
        BaseResponseDTO<Integer> response = new BaseResponseDTO<>();
        int countUser =  userProfileRepository.findAll().size();

        response.setData(countUser);
        response.setMessage("Successfull count");
        response.setTimestamp(new Date());
        response.setStatus(HttpStatus.OK.value());

        return ResponseEntity.ok(response);
    }
}
