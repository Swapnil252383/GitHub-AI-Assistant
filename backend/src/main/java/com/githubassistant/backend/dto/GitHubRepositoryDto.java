package com.githubassistant.backend.dto;

import java.time.Instant;

public record GitHubRepositoryDto(Long id, String name, String fullName, String owner,
                                  String description, String defaultBranch, String cloneUrl,
                                  String htmlUrl, String language, boolean isPrivate,
                                  Long sizeKb, Instant updatedAt) { }
