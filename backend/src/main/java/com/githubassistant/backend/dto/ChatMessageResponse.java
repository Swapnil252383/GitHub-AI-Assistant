package com.githubassistant.backend.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ChatMessageResponse(Long id, String role, String content,
                                  LocalDateTime createdAt, List<SourceCitation> sources) {
    public record SourceCitation(String filePath, Integer startLine, Integer endLine) { }
}
