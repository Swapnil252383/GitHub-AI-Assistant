package com.githubassistant.backend.indexing;

import com.githubassistant.backend.entity.ConnectedRepository;
import com.githubassistant.backend.entity.RepositorySyncStatus;
import com.githubassistant.backend.repository.ConnectedRepositoryRepository;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

@Service
public class RepositoryIndexWorker {
    private final ConnectedRepositoryRepository repositories;
    private final CodeFileScanner scanner;
    private final CodeChunkService chunker;
    private final VectorStore vectorStore;

    public RepositoryIndexWorker(ConnectedRepositoryRepository repositories, CodeFileScanner scanner,
                                 CodeChunkService chunker, VectorStore vectorStore) {
        this.repositories = repositories; this.scanner = scanner; this.chunker = chunker; this.vectorStore = vectorStore;
    }

    @Async("repositoryTaskExecutor")
    @Transactional
    public void indexAsync(Long recordId) {
        repositories.findById(recordId).ifPresent(repo -> {
            try {
                if (repo.getLocalPath() == null) throw new IllegalStateException("Local clone path is missing");
                Path root = Path.of(repo.getLocalPath()).toRealPath();
                // Remove earlier chunks for this user/repository before re-indexing.
                FilterExpressionBuilder filterBuilder = new FilterExpressionBuilder();
                vectorStore.delete(filterBuilder.and(
                    filterBuilder.eq("userId", repo.getUser().getId()),
                    filterBuilder.eq("githubRepoId", repo.getGithubRepoId())
                ).build());
                List<Document> documents = new ArrayList<>();
                try (var paths = scanner.scan(root)) {
                    var iterator = paths.iterator();
                    while (iterator.hasNext()) {
                        Path file = iterator.next();
                        if (Files.size(file) > 512 * 1024) continue;
                        String content = Files.readString(file, StandardCharsets.UTF_8);
                        String relative = root.relativize(file).toString().replace('\\', '/');
                        String language = extension(file.getFileName().toString());
                        for (CodeChunk chunk : chunker.chunk(content, 100, 15)) {
                            Map<String, Object> metadata = new HashMap<>();
                            metadata.put("userId", repo.getUser().getId());
                            metadata.put("githubRepoId", repo.getGithubRepoId());
                            metadata.put("filePath", relative);
                            metadata.put("startLine", chunk.startLine());
                            metadata.put("endLine", chunk.endLine());
                            metadata.put("language", language);
                            documents.add(new Document(chunk.content(), metadata));
                            if (documents.size() >= 100) {
                                vectorStore.add(List.copyOf(documents));
                                documents.clear();
                            }
                        }
                    }
                }
                if (!documents.isEmpty()) vectorStore.add(documents);
                repo.setStatus(RepositorySyncStatus.READY);
                repo.setErrorMessage(null);
                repositories.save(repo);
            } catch (Exception ex) {
                repo.setStatus(RepositorySyncStatus.FAILED);
                repo.setErrorMessage(ex.getMessage() == null ? "Indexing failed" : ex.getMessage().substring(0, Math.min(900, ex.getMessage().length())));
                repositories.save(repo);
            }
        });
    }

    private String extension(String name) {
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "unknown" : name.substring(dot + 1).toLowerCase();
    }
}
