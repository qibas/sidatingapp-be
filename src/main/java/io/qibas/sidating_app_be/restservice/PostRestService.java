package io.qibas.sidating_app_be.restservice;

import io.qibas.sidating_app_be.restdto.request.post.CreatePostRequestDto;
import io.qibas.sidating_app_be.restdto.request.post.DeletePostDto;
import io.qibas.sidating_app_be.restdto.request.post.LikePostDto;
import io.qibas.sidating_app_be.restdto.request.post.UpdatePostRequestDto;
import io.qibas.sidating_app_be.restdto.response.post.PostResponseDTO;

import java.util.List;
import java.util.UUID;

public interface PostRestService {
    
    List<PostResponseDTO> getAllPosts();    
    List<PostResponseDTO> getPostByUserId(UUID userProfileId);
    List<PostResponseDTO> getPostByDate(String dateString);
    List<PostResponseDTO> getPostByUserIdAndDate(UUID userId, String dateString);
    PostResponseDTO getPostById(UUID id);
    void deletePost(DeletePostDto deletePostDto);
    PostResponseDTO createPost(CreatePostRequestDto createPostRequestDto);
    PostResponseDTO updatePost(UpdatePostRequestDto updatePostRequestDto);
    void likePost(LikePostDto likePostDto);
    List<PostResponseDTO> getPostBySorting(String sortBy);
}