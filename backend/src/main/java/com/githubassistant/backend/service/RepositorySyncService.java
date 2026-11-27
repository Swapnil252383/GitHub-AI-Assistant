package com.githubassistant.backend.service;

import com.githubassistant.backend.dto.GitHubRepositoryDto;
import com.githubassistant.backend.dto.RepositoryStatusResponse;
import com.githubassistant.backend.dto.SyncAcceptedResponse;
import com.githubassistant.backend.entity.ConnectedRepository;
import com.githubassistant.backend.entity.RepositorySyncStatus;
import com.githubassistant.backend.entity.User;
import com.githubassistant.backend.github.GitHubService;
import com.githubassistant.backend.github.RepositoryCloneWorker;
import com.githubassistant.backend.repository.ConnectedRepositoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
public class RepositorySyncService {
    private final GitHubService githubService;
    private final RepositoryCloneWorker cloneWorker;
    private final ConnectedRepositoryRepository repository;
    private final UserService userService;

    public RepositorySyncService(GitHubService githubService, RepositoryCloneWorker cloneWorker,
                                 ConnectedRepositoryRepository repository, UserService userService) {
        this.githubService = githubService;
        this.cloneWorker = cloneWorker;
        this.repository = repository;
        this.userService = userService;
    }

    @Transactional
    public SyncAcceptedResponse startSync(Long githubRepoId, String githubId,
                                          org.springframework.security.core.Authentication authentication) {
        User user = userService.getByGithubId(githubId);
        GitHubRepositoryDto remote = githubService.findAccessibleRepository(githubRepoId, authentication);
        long maxSizeKb = 200L * 1024L;
        if (remote.sizeKb() != null && remote.sizeKb() > maxSizeKb) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Repository exceeds the configured 200 MB clone limit");
        }
        ConnectedRepository record = repository.findByUser_IdAndGithubRepoId(user.getId(), githubRepoId)
            .orElseGet(ConnectedRepository::new);
        if (record.getId() != null && record.getStatus() == RepositorySyncStatus.CLONING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Repository is already being cloned");
        }
        if (record.getId() != null && record.getStatus() == RepositorySyncStatus.CLONED &&
                record.getLocalPath() != null && Files.isDirectory(Path.of(record.getLocalPath()))) {
            return new SyncAcceptedResponse(githubRepoId, remote.name(), RepositorySyncStatus.CLONED, "Repository is already cloned");
        }
        record.setUser(user);
        record.setGithubRepoId(remote.id());
        record.setName(remote.name());
        record.setFullName(remote.fullName());
        record.setOwner(remote.owner());
        record.setDescription(remote.description());
        record.setDefaultBranch(remote.defaultBranch());
        record.setLanguage(remote.language());
        record.setIsPrivate(remote.isPrivate());
        record.setSizeKb(remote.sizeKb());
        record.setStatus(RepositorySyncStatus.CLONING);
        record.setErrorMessage(null);
        // Obtain token before scheduling work so an authorization error cannot leave a CLONING record.
        String token = githubService.accessToken(authentication);
        record = repository.saveAndFlush(record);
        Long recordId = record.getId();
        Long databaseUserId = user.getId();
        String cloneUrl = remote.cloneUrl();
        // Start the worker only after this transaction commits; otherwise the async thread
        // could query the record before it becomes visible in PostgreSQL.
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                cloneWorker.cloneAsync(recordId, databaseUserId, githubRepoId, cloneUrl, token);
            }
        });
        return new SyncAcceptedResponse(githubRepoId, remote.name(), RepositorySyncStatus.CLONING, "Repository cloning started");
    }

    @Transactional(readOnly = true)
    public List<RepositoryStatusResponse> listConnected(String githubId) {
        User user = userService.getByGithubId(githubId);
        return repository.findAllByUser_IdOrderByNameAsc(user.getId()).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RepositoryStatusResponse status(Long githubRepoId, String githubId) {
        User user = userService.getByGithubId(githubId);
        ConnectedRepository record = repository.findByUser_IdAndGithubRepoId(user.getId(), githubRepoId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Connected repository not found"));
        return toResponse(record);
    }

    @Transactional(readOnly = true)
    public ConnectedRepository getOwnedRepository(Long githubRepoId, String githubId) {
        User user = userService.getByGithubId(githubId);
        return repository.findByUser_IdAndGithubRepoId(user.getId(), githubRepoId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Connected repository not found"));
    }

    private RepositoryStatusResponse toResponse(ConnectedRepository record) {
        return new RepositoryStatusResponse(record.getGithubRepoId(), record.getName(), record.getFullName(),
            record.getStatus(), record.getLastSyncedAt(), record.getErrorMessage());
    }
}
