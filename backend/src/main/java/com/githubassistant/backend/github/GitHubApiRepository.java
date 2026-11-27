package com.githubassistant.backend.github;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

public record GitHubApiRepository(
    Long id,
    String name,
    @JsonProperty("full_name") String fullName,
    Owner owner,
    String description,
    @JsonProperty("default_branch") String defaultBranch,
    @JsonProperty("clone_url") String cloneUrl,
    @JsonProperty("html_url") String htmlUrl,
    String language,
    @JsonProperty("private") boolean isPrivate,
    Long size,
    @JsonProperty("updated_at") Instant updatedAt
) {
    public record Owner(String login) { }
}
