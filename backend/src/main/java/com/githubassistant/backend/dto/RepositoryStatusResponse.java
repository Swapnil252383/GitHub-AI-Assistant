package com.githubassistant.backend.dto;

import com.githubassistant.backend.entity.RepositorySyncStatus;
import java.time.LocalDateTime;

public record RepositoryStatusResponse(Long githubRepoId, String name, String fullName,
                                       RepositorySyncStatus status, LocalDateTime lastSyncedAt,
                                       String errorMessage) { }
