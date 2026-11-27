package com.githubassistant.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "connected_repositories",
       uniqueConstraints = @UniqueConstraint(name = "uk_user_github_repo", columnNames = {"user_id", "github_repo_id"}))
public class ConnectedRepository {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "github_repo_id", nullable = false)
    private Long githubRepoId;

    @Column(nullable = false)
    private String name;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String owner;

    @Column(length = 2000)
    private String description;

    @Column(name = "default_branch")
    private String defaultBranch;

    @Column(name = "local_path", length = 2000)
    private String localPath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RepositorySyncStatus status = RepositorySyncStatus.NOT_SYNCED;

    private String language;

    @Column(name = "is_private")
    private Boolean isPrivate;

    @Column(name = "size_kb")
    private Long sizeKb;

    @Column(name = "last_synced_at")
    private LocalDateTime lastSyncedAt;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public ConnectedRepository() { }

    public Long getId() { return id; }
    public Long getGithubRepoId() { return githubRepoId; }
    public void setGithubRepoId(Long githubRepoId) { this.githubRepoId = githubRepoId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDefaultBranch() { return defaultBranch; }
    public void setDefaultBranch(String defaultBranch) { this.defaultBranch = defaultBranch; }
    public String getLocalPath() { return localPath; }
    public void setLocalPath(String localPath) { this.localPath = localPath; }
    public RepositorySyncStatus getStatus() { return status; }
    public void setStatus(RepositorySyncStatus status) { this.status = status; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public Boolean getIsPrivate() { return isPrivate; }
    public void setIsPrivate(Boolean isPrivate) { this.isPrivate = isPrivate; }
    public Long getSizeKb() { return sizeKb; }
    public void setSizeKb(Long sizeKb) { this.sizeKb = sizeKb; }
    public LocalDateTime getLastSyncedAt() { return lastSyncedAt; }
    public void setLastSyncedAt(LocalDateTime lastSyncedAt) { this.lastSyncedAt = lastSyncedAt; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
