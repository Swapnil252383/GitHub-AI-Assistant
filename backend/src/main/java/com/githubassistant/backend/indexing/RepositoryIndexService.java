package com.githubassistant.backend.indexing;

import com.githubassistant.backend.dto.RepositoryStatusResponse;
import com.githubassistant.backend.entity.ConnectedRepository;
import com.githubassistant.backend.entity.RepositorySyncStatus;
import com.githubassistant.backend.repository.ConnectedRepositoryRepository;
import com.githubassistant.backend.service.RepositorySyncService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RepositoryIndexService {
    private final RepositorySyncService ownership;
    private final ConnectedRepositoryRepository repository;
    private final RepositoryIndexWorker worker;

    public RepositoryIndexService(RepositorySyncService ownership, ConnectedRepositoryRepository repository,
                                  RepositoryIndexWorker worker) {
        this.ownership = ownership; this.repository = repository; this.worker = worker;
    }

    @Transactional
    public RepositoryStatusResponse index(Long githubRepoId, String githubId) {
        ConnectedRepository record = ownership.getOwnedRepository(githubRepoId, githubId);
        if (record.getStatus() == RepositorySyncStatus.CLONING || record.getStatus() == RepositorySyncStatus.INDEXING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Repository is already being processed");
        }
        if (record.getStatus() != RepositorySyncStatus.CLONED && record.getStatus() != RepositorySyncStatus.FAILED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Repository must be cloned before indexing");
        }
        if (record.getLocalPath() == null) throw new ResponseStatusException(HttpStatus.CONFLICT, "Local clone is missing");
        record.setStatus(RepositorySyncStatus.INDEXING);
        record.setErrorMessage(null);
        repository.saveAndFlush(record);
        worker.indexAsync(record.getId());
        return new RepositoryStatusResponse(record.getGithubRepoId(), record.getName(), record.getFullName(), record.getStatus(), record.getLastSyncedAt(), null);
    }
}
