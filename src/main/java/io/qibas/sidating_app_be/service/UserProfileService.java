package io.qibas.sidating_app_be.service;

import java.util.List;
import java.util.UUID;


import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.dto.user.CreateUserDto;
import io.qibas.sidating_app_be.dto.user.ReadUserProfileDto;
import io.qibas.sidating_app_be.dto.user.UpdateUserDto;

public interface UserProfileService {

    UserProfile createUserProfile(CreateUserDto createUserDto);

    List<UserProfile> getAllUserProfile();

    UserProfile getUserProfile(UUID id);

    UserProfile updateUserProfile(UpdateUserDto updateUserDto);

    UserProfile deleteProfile(UUID id);

    Integer generateMatchScore(UUID user1, UUID user2);

    String getMatchMessage(int score);

    String getMatchImage(int score);

    List<ReadUserProfileDto> getAllUserProfileDto();
    ReadUserProfileDto getUserProfileDto(UUID id);
    List<ReadUserProfileDto> searchUserProfilesByName(String searchQuery);
}