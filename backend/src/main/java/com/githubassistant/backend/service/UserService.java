package com.githubassistant.backend.service;

import com.githubassistant.backend.entity.User;
import com.githubassistant.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {
    private final UserRepository userRepository;
    public UserService(UserRepository userRepository) { this.userRepository = userRepository; }

    @Transactional
    public User saveOrUpdateGitHubUser(String githubId, String username, String email, String avatarUrl) {
        if (githubId == null || githubId.isBlank()) throw new IllegalArgumentException("GitHub ID is required");
        User user = userRepository.findByGithubId(githubId)
            .orElseGet(() -> new User(githubId, username, email, avatarUrl));
        user.setUsername(username);
        if (email != null && !email.isBlank()) user.setEmail(email);
        if (avatarUrl != null && !avatarUrl.isBlank()) user.setAvatarUrl(avatarUrl);
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User getByGithubId(String githubId) {
        return userRepository.findByGithubId(githubId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User profile not found"));
    }
}
