package com.githubassistant.backend.service;

import com.githubassistant.backend.entity.User;
import com.githubassistant.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository);
    }

    @Test
    void saveUserDelegatesToRepository() {
        User user = user("github-123", "octocat");
        when(userRepository.save(user)).thenReturn(user);

        assertEquals(user, userService.saveUser(user));
        verify(userRepository).save(user);
    }

    @Test
    void findsUserById() {
        User user = user("github-123", "octocat");
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));

        assertEquals(Optional.of(user), userService.getUserById(7L));
        verify(userRepository).findById(7L);
    }

    @Test
    void findsUserByGithubId() {
        User user = user("github-123", "octocat");
        when(userRepository.findByGithubId("github-123")).thenReturn(Optional.of(user));

        assertEquals(Optional.of(user), userService.getUserByGithubId("github-123"));
    }

    @Test
    void findsUserByUsername() {
        User user = user("github-123", "octocat");
        when(userRepository.findByUsername("octocat")).thenReturn(Optional.of(user));

        assertEquals(Optional.of(user), userService.getUserByUsername("octocat"));
    }

    @Test
    void missingUsersAreReturnedAsEmptyOptionals() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        when(userRepository.findByGithubId("missing")).thenReturn(Optional.empty());
        when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());

        assertTrue(userService.getUserById(999L).isEmpty());
        assertTrue(userService.getUserByGithubId("missing").isEmpty());
        assertTrue(userService.getUserByUsername("missing").isEmpty());
    }

    @Test
    void savesNewGitHubUserAndAllowsMissingEmail() {
        when(userRepository.findByGithubId("12345")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User saved = userService.saveOrUpdateGitHubUser("12345", "octocat", null, "avatar.png");

        assertEquals("12345", saved.getGithubId());
        assertEquals("octocat", saved.getUsername());
        assertNull(saved.getEmail());
        assertEquals("avatar.png", saved.getAvatarUrl());
        verify(userRepository).save(saved);
    }

    @Test
    void updatesExistingGitHubUserAndPreservesCreatedAtAndEmailWhenMissing() {
        User existing = user("12345", "old-name");
        existing.setEmail("saved@example.com");
        existing.setAvatarUrl("old-avatar.png");
        existing.setCreatedAt(java.time.LocalDateTime.of(2025, 1, 2, 3, 4));
        when(userRepository.findByGithubId("12345")).thenReturn(Optional.of(existing));
        when(userRepository.save(existing)).thenReturn(existing);

        User updated = userService.saveOrUpdateGitHubUser("12345", "octocat", null, "new-avatar.png");

        assertEquals("octocat", updated.getUsername());
        assertEquals("saved@example.com", updated.getEmail());
        assertEquals("new-avatar.png", updated.getAvatarUrl());
        assertEquals(java.time.LocalDateTime.of(2025, 1, 2, 3, 4), updated.getCreatedAt());
        verify(userRepository).save(existing);
    }

    private User user(String githubId, String username) {
        User user = new User();
        user.setGithubId(githubId);
        user.setUsername(username);
        return user;
    }
}
