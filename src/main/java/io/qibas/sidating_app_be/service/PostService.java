package io.qibas.sidating_app_be.service;

import java.util.List;
import java.util.UUID;

import io.qibas.sidating_app_be.dto.post.CreatePostDto;
import io.qibas.sidating_app_be.dto.post.ReadPostDto;
import io.qibas.sidating_app_be.dto.post.UpdatePostDto;
import io.qibas.sidating_app_be.model.Post;

public interface PostService {

    Post createPost(CreatePostDto createPostDto);

    List<Post> getAllPosts(UUID userId, String sort);

    Post getPost(UUID id);

    Post updatePost(UpdatePostDto updatePostDto);

    Post deletePost(UUID id);

    Post likedPost(UUID postId, UUID userId);

    List<ReadPostDto> getAllPostsDto(UUID userId, String sort);
    ReadPostDto getPostDto(UUID id);
}
