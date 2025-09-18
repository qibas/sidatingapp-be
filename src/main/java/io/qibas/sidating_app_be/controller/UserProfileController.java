package io.qibas.sidating_app_be.controller;

import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.service.UserProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/profile")
public class UserProfileController {

    @Autowired
    private UserProfileService userProfileService;

    @GetMapping
    public String getAllProfile(Model model) {
        List<UserProfile> userProfilesList = userProfileService.getAllUserProfile();
        model.addAttribute("userProfiles", userProfilesList);
        return "profile/view-all";
    }

    @GetMapping("/{id}")
    public String getProfileById(@PathVariable UUID id, Model model) {
        UserProfile userProfile = userProfileService.getUserProfile(id);
        if (userProfile == null) {
            model.addAttribute("title", "Profile Not Found");
            model.addAttribute("message", "Profile with ID = " + id + " not found.");
            return "error/404";
        }
        model.addAttribute("userProfile", userProfile);
        return "profile/detail";
    }

    @GetMapping("/create")
    public String formProfile(Model model) {
        model.addAttribute("isEdit", false);
        model.addAttribute("userProfile", new UserProfile());
        return "profile/form";
    }

    @PostMapping("/create")
    public String createProfile(@ModelAttribute UserProfile userProfile, RedirectAttributes redirectAttributes) {
        UserProfile createdProfile = userProfileService.createUserProfile(userProfile);
        redirectAttributes.addFlashAttribute("successMessage",
                "Successfully create new profile with ID = " + createdProfile.getId());
        return "redirect:/profile";
    }

    @GetMapping("/update/{id}")
    public String formEditProfile(@PathVariable UUID id, Model model) {
        UserProfile userProfile = userProfileService.getUserProfile(id);
        if (userProfile == null) {
            model.addAttribute("title", "Profile Not Found");
            model.addAttribute("message", "Profile with ID = " + id + " not found.");
            return "error/404";
        }
        model.addAttribute("isEdit", true);
        model.addAttribute("userProfile", userProfile);
        model.addAttribute("profileId", id);
        return "profile/form";
    }

    @PostMapping("/update/{id}")
    public String updateProfile(@PathVariable UUID id,
                                @ModelAttribute UserProfile updatedProfile,
                                RedirectAttributes redirectAttributes) {
        UserProfile userProfile = userProfileService.updateUserProfile(updatedProfile);
        if (userProfile == null) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Profile with ID = " + id + " not found.");
        } else {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Successfully update profile with ID = " + id);
        }
        return "redirect:/profile";
    }

    @PostMapping("/delete/{id}")
    public String deleteProfile(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        UserProfile removed = userProfileService.deleteProfile(id);
        if (removed != null) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Successfully delete profile with ID = " + id);
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Profile with ID = " + id + " not found.");
        }
            
        return "redirect:/profile";
    }

    @GetMapping("/match")
    public String showMatchForm(Model model) {
        model.addAttribute("userProfiles", userProfileService.getAllUserProfile());
        return "profile/match";
    }
    
    @PostMapping("/match")
    public String calculateMatchScore(@RequestParam("user1Id") String user1Id,
                                  @RequestParam("user2Id") String user2Id,
                                  Model model) {
        UserProfile user1 = userProfileService.getUserProfile(UUID.fromString(user1Id));
        UserProfile user2 = userProfileService.getUserProfile(UUID.fromString(user2Id));

        // Logic match score
        int score = 0;
        if (user1 != null && user2 != null) {
            boolean sameGender = user1.getGender().equalsIgnoreCase(user2.getGender());
            java.util.Random rand = new java.util.Random();
            if (sameGender) {
                score = rand.nextInt(50); // 0..49
            } else {
                score = 50 + rand.nextInt(51); // 50..100
            }
        }
        UserProfile.MatchScore matchScore = UserProfile.MatchScore.builder()
                .score(score)
                .userProfile(user2)
                .build();

        String message = "";
        String imageUrl = "";
        if (score <= 50) {
            message = "Sebatas Teman";
            imageUrl = "https://image.idntimes.com/post/20250707/1000267415_0946f347-af1f-4e17-99fd-ac4c6d8f0b33.jpg";
        } else if (score <= 70) {
            message = "Teman Sejati";
            imageUrl = "https://pbs.twimg.com/media/FddMGmGVIAA1TZK.jpg";
        } else if (score <= 90) {
            message = "Cocok!";
            imageUrl = "https://i.pinimg.com/736x/ce/a8/9f/cea89fdbabc6429cc0cf192245ad75a5.jpg";
        } else {
            message = "Cinta Abadi";
            imageUrl = "https://i.pinimg.com/originals/7c/1e/8f/7c1e8f3a5d1f0b2f0d6e4a5b3e2c9f4b.jpg";
        }

        model.addAttribute("matchScore", matchScore);
        model.addAttribute("message", message);
        model.addAttribute("imageUrl", imageUrl);
        model.addAttribute("userProfiles", userProfileService.getAllUserProfile());
        model.addAttribute("user1Id", user1Id);
        model.addAttribute("user2Id", user2Id);

        return "profile/match";
    }
}