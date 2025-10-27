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

    List<ReadUserProfileDto> getAllUserProfileDto();

    List<ReadUserProfileDto> searchUserProfilesByName(String name);

    UserProfile getUserProfile(UUID id);
    
    ReadUserProfileDto getUserProfileDto(UUID id);
    
    UserProfile updateUserProfile(UpdateUserDto updateUserDto);

    UserProfile deleteProfile(UUID id);

    int getRandomMatchScore(UUID userId1, UUID userId2);

    String getMatchMessage(int score);

    String getMatchImage(int score);
}