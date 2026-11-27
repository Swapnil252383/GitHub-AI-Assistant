package com.githubassistant.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(@NotBlank String message) { }
