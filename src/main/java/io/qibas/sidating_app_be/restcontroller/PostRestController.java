package io.qibas.sidating_app_be.restcontroller;

import io.qibas.sidating_app_be.restdto.request.post.CreatePostRequestDto;
import io.qibas.sidating_app_be.restdto.request.post.DeletePostDto;
import io.qibas.sidating_app_be.restdto.request.post.UpdatePostRequestDto;
import io.qibas.sidating_app_be.restdto.request.post.LikePostDto;
import io.qibas.sidating_app_be.restdto.response.BaseResponseDTO;
import io.qibas.sidating_app_be.restdto.response.post.PostResponseDTO;
import io.qibas.sidating_app_be.restservice.PostRestService;

import org.springframework.validation.FieldError;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

// import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/posts")
public class PostRestController{

    @Autowired
    private PostRestService postRestService;

    public static final String CREATE_POST = "/create";
    public static final String UPDATE_POST = "/update";
    public static final String DELETE_POST = "/delete";
    public static final String LIKE_POST = "/like";
    public static final String VIEW_POST = "/{id}";

    @GetMapping()
    public ResponseEntity<BaseResponseDTO<List<PostResponseDTO>>> getAllPost(
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String sortBy
            ) {
        var baseResponseDTO = new BaseResponseDTO<List<PostResponseDTO>>();

        List<PostResponseDTO> posts;

        if (userId != null && date != null) {
            posts = postRestService.getPostByUserIdAndDate(userId, date);
        }

        else if (userId != null) {
            posts = postRestService.getPostByUserId(userId);
        }

        else if (date != null) {
            posts = postRestService.getPostByDate(date);
        }

        else if (sortBy != null) {
            posts = postRestService.getPostBySorting(sortBy);
        }

        else {
            posts = postRestService.getAllPosts();
        }

        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(posts);
        baseResponseDTO.setMessage("Posts retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }

    
    @PostMapping(CREATE_POST)
    public ResponseEntity<BaseResponseDTO<PostResponseDTO>> createPost(
        @Valid @RequestBody CreatePostRequestDto createPostRequestDTO,
            BindingResult bindingResult) {
        var baseResponseDTO = new BaseResponseDTO<PostResponseDTO>();

        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            List<FieldError> errors = bindingResult.getFieldErrors();
            for (FieldError error : errors) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }

            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

            try {
                PostResponseDTO post = postRestService.createPost(createPostRequestDTO);

                if (post == null) {
                    baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
                    baseResponseDTO.setMessage("Post Gagal Dibuat");
                    baseResponseDTO.setTimestamp(new Date());
                    return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
                }

                baseResponseDTO.setStatus(HttpStatus.CREATED.value()); // ✅ Use 201 for creation
                baseResponseDTO.setData(post);
                baseResponseDTO.setMessage("Post created successfully");
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
                
            } catch (IllegalArgumentException e) {
                // ✅ This will catch user not found from service
                baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
                baseResponseDTO.setMessage(e.getMessage());
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
            } catch (Exception e) {
                baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
                baseResponseDTO.setMessage("An unexpected error occurred while creating the post");
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
            }
        }

    @PutMapping(UPDATE_POST)
    public ResponseEntity<BaseResponseDTO<PostResponseDTO>> updatePost(
            @Valid @RequestBody UpdatePostRequestDto updatePostRequestDTO,
            BindingResult bindingResult) {
        var baseResponseDTO = new BaseResponseDTO<PostResponseDTO>();

        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            List<FieldError> errors = bindingResult.getFieldErrors();
            for (FieldError error : errors) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        try {
            PostResponseDTO post = postRestService.updatePost(updatePostRequestDTO);
    
            if (post == null) {
                baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
                baseResponseDTO.setMessage("Failed to update post: Post with id " + updatePostRequestDTO.getId() + " not found");
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
            }
    
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setData(post);
            baseResponseDTO.setMessage("Post updated successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (SecurityException e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Failed to update post: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("An error occurred while updating the post");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping(DELETE_POST)
    public ResponseEntity<BaseResponseDTO<Void>> deletePost(@Valid @RequestBody DeletePostDto deletePostRequestDTO, BindingResult bindingResult) {
        var baseResponseDTO = new BaseResponseDTO<Void>();

        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            List<FieldError> errors = bindingResult.getFieldErrors();
            for (FieldError error : errors) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        if (postRestService.getPostById(deletePostRequestDTO.getId()) == null) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Failed to delete post with id " + deletePostRequestDTO.getId() + " : Post not found");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        try {
            postRestService.deletePost(deletePostRequestDTO);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Post deleted successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (SecurityException e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Failed to delete post: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("An error occurred while deleting the post");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(LIKE_POST) //done checking
    public ResponseEntity<BaseResponseDTO<Void>> likePost(
            @Valid @RequestBody LikePostDto likePostRequestDTO,
            BindingResult bindingResult) {
        var baseResponseDTO = new BaseResponseDTO<Void>();

        if (bindingResult.hasFieldErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            List<FieldError> errors = bindingResult.getFieldErrors();
            for (FieldError error : errors) {
                errorMessages.append(error.getDefaultMessage()).append("; ");
            }
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        if (likePostRequestDTO.getId() == null) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage("Post ID is required");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        try {
            PostResponseDTO existingPost = postRestService.getPostById(likePostRequestDTO.getId());
            if (existingPost == null) {
                baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
                baseResponseDTO.setMessage("Failed to like post: Post not found");
                baseResponseDTO.setTimestamp(new Date());
                return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
            }

            postRestService.likePost(likePostRequestDTO);
            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Post liked successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("An error occurred while liking the post");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(VIEW_POST)
    public ResponseEntity<BaseResponseDTO<PostResponseDTO>> getPost(@PathVariable UUID id) {
        var baseResponseDTO = new BaseResponseDTO<PostResponseDTO>();

        PostResponseDTO post = postRestService.getPostById(id);

        if (post == null) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage("Post with id " + id + " not found");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        }
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(post);
        baseResponseDTO.setMessage("Post retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());
        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }
}