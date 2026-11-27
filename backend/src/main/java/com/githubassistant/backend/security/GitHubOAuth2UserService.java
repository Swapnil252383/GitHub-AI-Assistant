package com.githubassistant.backend.security;

import com.githubassistant.backend.service.UserService;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
public class GitHubOAuth2UserService extends DefaultOAuth2UserService {
    private final UserService userService;

    public GitHubOAuth2UserService(UserService userService) {
        this.userService = userService;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest request) throws OAuth2AuthenticationException {
        OAuth2User principal = super.loadUser(request);
        Object id = principal.getAttributes().get("id");
        if (id == null) {
            throw new OAuth2AuthenticationException(new OAuth2Error("missing_github_id"), "GitHub did not return a user ID");
        }
        String githubId = String.valueOf(id);
        String username = text(principal, "login");
        if (username == null) username = text(principal, "name");
        if (username == null) username = githubId;
        userService.saveOrUpdateGitHubUser(githubId, username,
                text(principal, "email"), text(principal, "avatar_url"));
        return principal;
    }

    private String text(OAuth2User user, String key) {
        Object value = user.getAttributes().get(key);
        return value == null ? null : value.toString();
    }
}
