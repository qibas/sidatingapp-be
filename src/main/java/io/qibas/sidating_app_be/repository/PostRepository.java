package io.qibas.sidating_app_be.repository;
import io.qibas.sidating_app_be.model.Post;
import java.util.UUID;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PostRepository extends JpaRepository<Post, UUID>{
    
    @Query("SELECT p FROM Post p WHERE p.userProfileId = :userProfileId AND p.deletedAt IS NULL")
    List<Post> findByUserProfileId(@Param("userProfileId") UUID userProfileId);
    
    // 2. Find posts by date range (not deleted)
    @Query("SELECT p FROM Post p WHERE p.createdAt BETWEEN :startDate AND :endDate AND p.deletedAt IS NULL")
    List<Post> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, 
                                     @Param("endDate") LocalDateTime endDate);
    
    // 3. Find posts by user and date range (not deleted)
    @Query("SELECT p FROM Post p WHERE p.userProfileId = :userProfileId AND p.createdAt BETWEEN :startDate AND :endDate AND p.deletedAt IS NULL")
    List<Post> findByUserProfileIdAndCreatedAtBetween(@Param("userProfileId") UUID userProfileId,
                                                     @Param("startDate") LocalDateTime startDate,
                                                     @Param("endDate") LocalDateTime endDate);
                                                     
    @Query("SELECT p FROM Post p WHERE p.deletedAt IS NULL")
    List<Post> findAllNotDeleted();
    
    
    @Query("SELECT p FROM Post p LEFT JOIN FETCH p.userProfile WHERE p.deletedAt IS NULL AND p.id = :id")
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
