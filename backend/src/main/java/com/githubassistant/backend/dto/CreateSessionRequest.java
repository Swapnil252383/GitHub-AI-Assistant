package com.githubassistant.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateSessionRequest(@NotBlank String title) { }
