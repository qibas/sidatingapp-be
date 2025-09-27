package io.qibas.sidating_app_be.repository;
import io.qibas.sidating_app_be.model.UserProfile;

import java.util.UUID;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserProfileRepository extends JpaRepository<UserProfile, UUID>{
    
    @Query("SELECT u FROM UserProfile u WHERE u.deletedAt IS NULL")
    List<UserProfile> findAllNotDeleted();
    
    
    @Query("SELECT u FROM UserProfile u WHERE u.id = :id AND u.deletedAt IS NULL")
    Optional<UserProfile> findByIdNotDeleted(@Param("id") UUID id);
    

    @Query("SELECT u FROM UserProfile u WHERE u.gender = :gender AND u.deletedAt IS NULL")
    List<UserProfile> findByGenderNotDeleted(@Param("gender") String gender);

    List<UserProfile> findByNameContainingIgnoreCaseAndDeletedAtIsNull(String name);
    

    List<UserProfile> findByNameContainingIgnoreCaseAndDeletedAtIsNullOrNicknameContainingIgnoreCaseAndDeletedAtIsNull(String name, String nickname);

}
