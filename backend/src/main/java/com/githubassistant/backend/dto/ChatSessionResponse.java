package com.githubassistant.backend.dto;

import java.time.LocalDateTime;

public record ChatSessionResponse(Long id, Long githubRepoId, String title,
                                  LocalDateTime createdAt, LocalDateTime updatedAt) { }
