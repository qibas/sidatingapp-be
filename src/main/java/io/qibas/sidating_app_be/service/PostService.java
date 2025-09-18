package io.qibas.sidating_app_be.service;
import java.util.List;
import java.util.UUID;
import io.qibas.sidating_app_be.model.Post;
public interface PostService {

    Post createPost(Post post);

    List<Post> getAllPosts(UUID userId, String sort);

    Post getPost(UUID id);

    Post updatePost(Post post);

    Post deletePost(UUID id);

    Post likedPost(UUID postId, UUID userId);
}
