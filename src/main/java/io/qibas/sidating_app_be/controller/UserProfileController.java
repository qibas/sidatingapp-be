package io.qibas.sidating_app_be.controller;

import io.qibas.sidating_app_be.dto.user.CreateUserDto;
import io.qibas.sidating_app_be.dto.user.ReadUserProfileDto;
import io.qibas.sidating_app_be.dto.user.UpdateUserDto;

import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.service.UserProfileService;

import jakarta.validation.Valid;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/profile")
public class UserProfileController {

    @Autowired
    private UserProfileService userProfileService;

    @GetMapping({"", "/"})
    public String getAllProfile(@RequestParam(value = "search", required = false) String searchQuery,
                               Model model) {
        List<ReadUserProfileDto> userProfilesList;

        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            userProfilesList = userProfileService.searchUserProfilesByName(searchQuery);
            model.addAttribute("searchQuery", searchQuery);

            if (userProfilesList.isEmpty()) {
                model.addAttribute("searchMessage", "No profiles found for '" + searchQuery + "'");
            } else {
                model.addAttribute("searchMessage", userProfilesList.size() + " profile(s) found for '" + searchQuery + "'");
            }
        } else {
            userProfilesList = userProfileService.getAllUserProfileDto();
            model.addAttribute("searchQuery", "");
        }

        model.addAttribute("userProfiles", userProfilesList);
        return "profile/view-all";
    }

    @GetMapping("/{id}")
    public String getProfileById(@PathVariable UUID id, Model model) {
        ReadUserProfileDto userProfileDto = userProfileService.getUserProfileDto(id);
        if (userProfileDto == null) {
            model.addAttribute("title", "Profile Not Found");
            model.addAttribute("message", "Profile with ID = " + id + " not found.");
            return "error/404";
        }
        model.addAttribute("userProfile", userProfileDto);
        model.addAttribute("userProfile", userProfileDto);
        return "profile/detail";
    }


    @GetMapping("/create")
    public String formProfile(Model model) {
        CreateUserDto createUserDto = new CreateUserDto();
        // createUserDto.setIsActive(true);

        model.addAttribute("isEdit", false);
        model.addAttribute("createUserDto", createUserDto);
        model.addAttribute("updateUserDto", new UpdateUserDto());
        model.addAttribute("createUserDto", createUserDto);
        model.addAttribute("updateUserDto", new UpdateUserDto());
        return "profile/form";
    }


    @PostMapping("/create")
    public String createProfile(@Valid @ModelAttribute CreateUserDto createUserDto,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            model.addAttribute("updateUserDto", new UpdateUserDto()); // ← Add dummy untuk error case
            return "profile/form";
        }

        try {
            UserProfile createdProfile = userProfileService.createUserProfile(createUserDto);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Successfully created new profile with ID = " + createdProfile.getId());
            return "redirect:/profile";
        } catch (Exception e) {
            model.addAttribute("isEdit", false);
            model.addAttribute("updateUserDto", new UpdateUserDto()); // ← Add dummy untuk error case
            model.addAttribute("errorMessage", "Error creating profile: " + e.getMessage());
            return "profile/form";
        }
    }


    @GetMapping("/update/{id}")
    public String formEditProfile(@PathVariable UUID id, Model model) {
        UserProfile userProfile = userProfileService.getUserProfile(id);
        if (userProfile == null) {
            model.addAttribute("title", "Profile Not Found");
            model.addAttribute("message", "Profile with ID = " + id + " not found.");
            return "error/404";
        }

        UpdateUserDto updateUserDto = UpdateUserDto.builder()
                .id(userProfile.getId())
                .name(userProfile.getName())
                .nickname(userProfile.getNickname())
                .email(userProfile.getEmail())
                .phoneNumber(userProfile.getPhoneNumber())
                .birthdate(userProfile.getBirthdate())
                .gender(userProfile.getGender())
                .location(userProfile.getLocation())
                .bio(userProfile.getBio())
                .hobbies(userProfile.getHobbies())
                .interests(userProfile.getInterests())
                .isActive(userProfile.isActive())
                .build();

        model.addAttribute("isEdit", true);
        model.addAttribute("updateUserDto", updateUserDto);
        model.addAttribute("createUserDto", new CreateUserDto()); // ← Add dummy object untuk avoid error
        model.addAttribute("updateUserDto", updateUserDto);
        model.addAttribute("createUserDto", new CreateUserDto()); // ← Add dummy object untuk avoid error
        model.addAttribute("profileId", id);
        return "profile/form";
    }



    @PostMapping("/update/{id}")
    public String updateProfile(@PathVariable UUID id,
                               @Valid @ModelAttribute UpdateUserDto updateUserDto,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            model.addAttribute("createUserDto", new CreateUserDto()); // ← Add dummy untuk error case
            model.addAttribute("profileId", id);
            return "profile/form";
        }

        try {
            updateUserDto.setId(id);
            // updateUserDto.setIsActive(true);

            UserProfile updatedProfile = userProfileService.updateUserProfile(updateUserDto);

            if (updatedProfile == null) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Profile with ID = " + id + " not found.");

            } else {
                redirectAttributes.addFlashAttribute("successMessage",
                        "Successfully updated profile with ID = " + id);
            }
            return "redirect:/profile";
        } catch (Exception e) {
            model.addAttribute("isEdit", true);
            model.addAttribute("createUserDto", new CreateUserDto()); // ← Add dummy untuk error case
            model.addAttribute("profileId", id);
            model.addAttribute("errorMessage", "Error updating profile: " + e.getMessage());
            return "profile/form";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteProfile(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        UserProfile deletedProfile = userProfileService.deleteProfile(id);
        if (deletedProfile != null) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Successfully deleted profile with ID = " + id);
                   
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Profile with ID = " + id + " not found.");
        }
        return "redirect:/profile";
    }


    @GetMapping("/match")
    public String matchForm(Model model) {
        List<UserProfile> userProfiles = userProfileService.getAllUserProfile();
        model.addAttribute("userProfiles", userProfiles);
        return "profile/match";
    }


    @PostMapping("/match")
    public String matchScore(@RequestParam UUID user1Id,
                        @RequestParam UUID user2Id,
                        Model model) {
        List<UserProfile> userProfiles = userProfileService.getAllUserProfile();
        model.addAttribute("userProfiles", userProfiles);

        if (user1Id.equals(user2Id)) {
            model.addAttribute("errorMessage", "Please select two different users for matching.");
            return "profile/match";
        }

        Integer score = userProfileService.getRandomMatchScore(user1Id, user2Id);
        if (score == null || score == 0) {
            model.addAttribute("errorMessage", "One or both users not found.");
            return "profile/match";
        }

        UserProfile userProfile1 = userProfileService.getUserProfile(user1Id);
        UserProfile userProfile2 = userProfileService.getUserProfile(user2Id);

        model.addAttribute("user1", userProfile1);
        model.addAttribute("user2", userProfile2);
        model.addAttribute("score", score);
        model.addAttribute("message", userProfileService.getMatchMessage(score));
        model.addAttribute("imageUrl", userProfileService.getMatchImage(score));

        // Add selected user IDs back to template for form persistence
        model.addAttribute("user1Id", user1Id);
        model.addAttribute("user2Id", user2Id);
        
        return "profile/match";
    }
}