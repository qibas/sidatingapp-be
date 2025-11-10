package io.qibas.sidating_app_be.repository;
import io.qibas.sidating_app_be.model.UserProfile;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, UUID> {
    
    @Query("SELECT u FROM UserProfile u WHERE u.deletedAt IS NULL AND (u.isActive IS NULL OR u.isActive = true)")
    List<UserProfile> findAllActive();

    @Query("SELECT u FROM UserProfile u WHERE u.id = :id AND u.deletedAt IS NULL AND (u.isActive IS NULL OR u.isActive = true)")
    Optional<UserProfile> findActiveById(@Param("id") UUID id);
    
    @Query("SELECT u FROM UserProfile u WHERE u.name LIKE %:name% AND u.deletedAt IS NULL AND (u.isActive IS NULL OR u.isActive = true)")
    List<UserProfile> findByNameContainingIgnoreCaseAndIsActiveTrueAndDeletedAtIsNull(@Param("name") String name);

    UserProfile findByUsername(String username);
}
