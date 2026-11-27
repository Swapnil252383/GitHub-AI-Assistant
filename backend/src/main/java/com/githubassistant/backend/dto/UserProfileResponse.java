package com.githubassistant.backend.dto;

import java.time.LocalDateTime;

public record UserProfileResponse(Long id, String githubId, String username,
                                  String email, String avatarUrl, LocalDateTime createdAt) { }
