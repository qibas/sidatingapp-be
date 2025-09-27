package io.qibas.sidating_app_be.repository;
import io.qibas.sidating_app_be.model.Post;
import java.util.UUID;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostRepository extends JpaRepository<Post, UUID>{
    
    @Query("SELECT p FROM Post p WHERE p.deletedAt IS NULL")
    List<Post> findAllNotDeleted();
    
    
    @Query("SELECT p FROM Post p WHERE p.id = :id AND p.deletedAt IS NULL")
    Optional<Post> findByIdNotDeleted(@Param("id") UUID id);
    
    
    @Query("SELECT p FROM Post p WHERE p.userProfileId = :userProfileId AND p.deletedAt IS NULL ORDER BY " +
           "CASE WHEN :sort = 'asc' THEN p.createdAt END ASC, " +
           "CASE WHEN :sort = 'desc' THEN p.createdAt END DESC")
    List<Post> findByUserProfileIdNotDeletedWithSort(@Param("userProfileId") UUID userProfileId, @Param("sort") String sort);
    
    
    @Query("SELECT p FROM Post p WHERE p.deletedAt IS NULL ORDER BY " +
           "CASE WHEN :sort = 'asc' THEN p.createdAt END ASC, " +
           "CASE WHEN :sort = 'desc' THEN p.createdAt END DESC")
    List<Post> findAllNotDeletedWithSort(@Param("sort") String sort);
}
