package com.githubassistant.backend.dto;

import com.githubassistant.backend.entity.RepositorySyncStatus;

public record SyncAcceptedResponse(Long githubRepoId, String repositoryName,
                                   RepositorySyncStatus status, String message) { }
