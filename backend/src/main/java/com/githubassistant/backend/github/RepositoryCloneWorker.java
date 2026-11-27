package com.githubassistant.backend.github;

import com.githubassistant.backend.entity.ConnectedRepository;
import com.githubassistant.backend.entity.RepositorySyncStatus;
import com.githubassistant.backend.repository.ConnectedRepositoryRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.time.LocalDateTime;

@Service
public class RepositoryCloneWorker {
    private final ConnectedRepositoryRepository repository;
    private final RepositoryCloneService cloneService;

    public RepositoryCloneWorker(ConnectedRepositoryRepository repository, RepositoryCloneService cloneService) {
        this.repository = repository;
        this.cloneService = cloneService;
    }

    @Async("repositoryTaskExecutor")
    public void cloneAsync(Long recordId, Long userId, Long githubRepoId, String cloneUrl, String token) {
        repository.findById(recordId).ifPresent(record -> {
            try {
                Path path = cloneService.cloneRepository(userId, githubRepoId, cloneUrl, token);
                record.setLocalPath(path.toString());
                record.setStatus(RepositorySyncStatus.CLONED);
                record.setLastSyncedAt(LocalDateTime.now());
                record.setErrorMessage(null);
                repository.save(record);
            } catch (Exception ex) {
                record.setStatus(RepositorySyncStatus.FAILED);
                record.setErrorMessage(safeMessage(ex));
                repository.save(record);
            }
        });
    }

    private String safeMessage(Exception ex) {
        String message = ex.getMessage();
        if (message == null || message.isBlank()) return "Repository clone failed";
        // Avoid persisting anything that resembles an embedded credential.
        return message.replaceAll("(?i)https://[^/@]+:[^/@]+@", "https://[REDACTED]@")
                      .substring(0, Math.min(message.length(), 900));
    }
}
