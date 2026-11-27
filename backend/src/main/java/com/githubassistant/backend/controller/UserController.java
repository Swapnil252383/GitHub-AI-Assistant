package com.githubassistant.backend.controller;

import com.githubassistant.backend.dto.UserProfileResponse;
import com.githubassistant.backend.entity.User;
import com.githubassistant.backend.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {
    private final UserService userService;
    public UserController(UserService userService) { this.userService = userService; }

    @GetMapping("/api/me")
    public UserProfileResponse me(@AuthenticationPrincipal OAuth2User principal) {
        String githubId = String.valueOf(principal.getAttribute("id"));
        User user = userService.getByGithubId(githubId);
        return new UserProfileResponse(user.getId(), user.getGithubId(), user.getUsername(),
                user.getEmail(), user.getAvatarUrl(), user.getCreatedAt());
    }
}
