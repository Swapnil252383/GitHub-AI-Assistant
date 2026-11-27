package com.githubassistant.backend.github;

import com.githubassistant.backend.dto.GitHubRepositoryDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;

@Service
public class GitHubService {
    private final OAuth2AuthorizedClientManager clientManager;
    private final RestClient restClient;
    private final String apiVersion;

    public GitHubService(OAuth2AuthorizedClientManager clientManager,
                         RestClient.Builder builder,
                         @Value("${app.github.api-base-url:https://api.github.com}") String baseUrl,
                         @Value("${app.github.api-version:2026-03-10}") String apiVersion) {
        this.clientManager = clientManager;
        this.restClient = builder.baseUrl(baseUrl).build();
        this.apiVersion = apiVersion;
    }

    public String accessToken(Authentication authentication) {
        OAuth2AuthorizedClient client = clientManager.authorize(
            OAuth2AuthorizeRequest.withClientRegistrationId("github").principal(authentication).build());
        if (client == null || client.getAccessToken() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "GitHub authorization is missing or expired. Please sign in again.");
        }
        return client.getAccessToken().getTokenValue();
    }

    public List<GitHubRepositoryDto> listRepositories(Authentication authentication) {
        String token = accessToken(authentication);
        List<GitHubRepositoryDto> result = new ArrayList<>();
        for (int page = 1; page <= 100; page++) {
            List<GitHubApiRepository> batch = restClient.get()
                .uri(uri -> uri.path("/user/repos").queryParam("per_page", 100).queryParam("page", page)
                    .queryParam("sort", "updated").build())
                .headers(headers -> applyHeaders(headers, token))
                .retrieve()
                .body(new ParameterizedTypeReference<List<GitHubApiRepository>>() { });
            if (batch == null || batch.isEmpty()) break;
            batch.stream().map(this::toDto).forEach(result::add);
            if (batch.size() < 100) break;
        }
        return result;
    }

    public GitHubRepositoryDto findAccessibleRepository(Long githubRepoId, Authentication authentication) {
        return listRepositories(authentication).stream()
            .filter(repo -> repo.id().equals(githubRepoId))
            .findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Repository not found or not accessible to this GitHub account"));
    }

    private void applyHeaders(HttpHeaders headers, String token) {
        headers.setBearerAuth(token);
        headers.setAccept(List.of(MediaType.parseMediaType("application/vnd.github+json")));
        headers.set("X-GitHub-Api-Version", apiVersion);
    }

    private GitHubRepositoryDto toDto(GitHubApiRepository repo) {
        return new GitHubRepositoryDto(repo.id(), repo.name(), repo.fullName(),
            repo.owner() == null ? null : repo.owner().login(), repo.description(), repo.defaultBranch(),
            repo.cloneUrl(), repo.htmlUrl(), repo.language(), repo.isPrivate(), repo.size(), repo.updatedAt());
    }
}
