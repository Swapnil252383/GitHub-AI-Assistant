package com.githubassistant.backend.indexing;

public record CodeChunk(String content, int startLine, int endLine) { }
