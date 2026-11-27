package com.githubassistant.backend.entity;

public enum RepositorySyncStatus {
    NOT_SYNCED,
    CLONING,
    CLONED,
    INDEXING,
    READY,
    FAILED
}
