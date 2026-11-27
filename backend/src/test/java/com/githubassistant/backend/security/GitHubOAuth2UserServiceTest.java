package com.githubassistant.backend.security;

import com.githubassistant.backend.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.mockito.MockedConstruction;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GitHubOAuth2UserServiceTest {

    private final UserService userService = mock(UserService.class);

    @Test
    void savesProfileAndReturnsOriginalOAuth2User() {
        OAuth2UserRequest request = mock(OAuth2UserRequest.class);
        OAuth2User profile = githubProfile(987654L, "octocat", "The Octocat", "octocat@example.com");
        try (MockedConstruction<DefaultOAuth2UserService> delegates = mockConstruction(DefaultOAuth2UserService.class)) {
            GitHubOAuth2UserService oauth2UserService = new GitHubOAuth2UserService(userService);
            when(delegates.constructed().getFirst().loadUser(request)).thenReturn(profile);

            OAuth2User result = oauth2UserService.loadUser(request);

            assertSame(profile, result);
            verify(userService).saveOrUpdateGitHubUser(
                    "987654", "octocat", "octocat@example.com", "https://example.com/avatar.png");
        }
    }

    @Test
    void usesGitHubNameWhenLoginIsUnavailable() {
        OAuth2UserRequest request = mock(OAuth2UserRequest.class);
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("id", 987654L);
        attributes.put("name", "The Octocat");
        attributes.put("email", null);
        attributes.put("avatar_url", "https://example.com/avatar.png");
        OAuth2User profile = principal(attributes);
        try (MockedConstruction<DefaultOAuth2UserService> delegates = mockConstruction(DefaultOAuth2UserService.class)) {
            GitHubOAuth2UserService oauth2UserService = new GitHubOAuth2UserService(userService);
            when(delegates.constructed().getFirst().loadUser(request)).thenReturn(profile);

            oauth2UserService.loadUser(request);

            verify(userService).saveOrUpdateGitHubUser(
                    "987654", "The Octocat", null, "https://example.com/avatar.png");
        }
    }

    @Test
    void rejectsProfileWithoutGitHubId() {
        OAuth2UserRequest request = mock(OAuth2UserRequest.class);
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("login", "octocat");
        OAuth2User profile = mock(OAuth2User.class);
        when(profile.getAttributes()).thenReturn(attributes);
        try (MockedConstruction<DefaultOAuth2UserService> delegates = mockConstruction(DefaultOAuth2UserService.class)) {
            GitHubOAuth2UserService oauth2UserService = new GitHubOAuth2UserService(userService);
            when(delegates.constructed().getFirst().loadUser(request)).thenReturn(profile);

            assertThrows(OAuth2AuthenticationException.class, () -> oauth2UserService.loadUser(request));
        }
    }

    private OAuth2User githubProfile(Long id, String login, String name, String email) {
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("id", id);
        attributes.put("login", login);
        attributes.put("name", name);
        attributes.put("email", email);
        attributes.put("avatar_url", "https://example.com/avatar.png");
        return principal(attributes);
    }

    private OAuth2User principal(Map<String, Object> attributes) {
        return new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")), attributes, "id");
    }
}
