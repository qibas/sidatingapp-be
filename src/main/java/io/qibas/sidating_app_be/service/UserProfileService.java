package io.qibas.sidating_app_be.service;

import java.util.List;
import java.util.UUID;

// import io.qibas.sidating_app_be.model.MatchScore;
import io.qibas.sidating_app_be.model.UserProfile;

public interface UserProfileService {

    UserProfile createUserProfile(UserProfile userProfile);

    List<UserProfile> getAllUserProfile();

    UserProfile getUserProfile(UUID id);

    UserProfile updateUserProfile(UserProfile userProfile);

    UserProfile deleteProfile(UUID id);

    UserProfile.MatchScore generateMatchScore(UserProfile user1, UserProfile user2);

}