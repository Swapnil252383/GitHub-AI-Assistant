package com.githubassistant.backend.controller;

import com.githubassistant.backend.config.SecurityConfig;
import com.githubassistant.backend.entity.User;
import com.githubassistant.backend.security.GitHubOAuth2UserService;
import com.githubassistant.backend.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = {HealthController.class, UserController.class},
        properties = {
                "spring.security.oauth2.client.registration.github.client-id=test-client-id",
                "spring.security.oauth2.client.registration.github.client-secret=test-client-secret",
                "app.oauth2.success-redirect=http://localhost:8080/api/me"
        })
@Import(SecurityConfig.class)
class UserControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private GitHubOAuth2UserService gitHubOAuth2UserService;

    @Test
    void healthEndpointIsPublic() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk());
    }

    @Test
    void currentUserEndpointReturns401WithoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void currentUserEndpointReturnsAuthenticatedProfile() throws Exception {
        User user = new User();
        user.setId(7L);
        user.setGithubId("123456");
        user.setUsername("octocat");
        user.setEmail(null);
        user.setAvatarUrl("https://example.com/avatar.png");
        user.setCreatedAt(LocalDateTime.of(2025, 1, 2, 3, 4));
        when(userService.getUserByGithubId("123456")).thenReturn(Optional.of(user));

        mockMvc.perform(get("/api/me")
                        .with(oauth2Login().attributes(attributes -> attributes.put("id", 123456L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.githubId").value("123456"))
                .andExpect(jsonPath("$.username").value("octocat"))
                .andExpect(jsonPath("$.email").value(nullValue()))
                .andExpect(jsonPath("$.accessToken").doesNotExist())
                .andExpect(jsonPath("$.avatarUrl").value("https://example.com/avatar.png"))
                .andExpect(jsonPath("$.createdAt").value("2025-01-02T03:04:00"));
    }

    @Test
    void currentUserEndpointReturnsNotFoundWhenProfileWasNotPersisted() throws Exception {
        when(userService.getUserByGithubId("123456")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/me")
                        .with(oauth2Login().attributes(attributes -> attributes.put("id", 123456L))))
                .andExpect(status().isNotFound());
    }
}
