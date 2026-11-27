package com.githubassistant.backend.github;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class RepositoryCloneService {
    private final Path storageRoot;
    private final int cloneDepth;

    public RepositoryCloneService(
            @Value("${app.repositories.storage-root:./storage/repositories}") String storageRoot,
            @Value("${app.repositories.clone-depth:1}") int cloneDepth) throws IOException {
        this.storageRoot = Path.of(storageRoot).toAbsolutePath().normalize();
        this.cloneDepth = cloneDepth;
        Files.createDirectories(this.storageRoot);
    }

    public Path cloneRepository(Long userId, Long githubRepoId, String cloneUrl, String accessToken) throws Exception {
        validateGitHubUrl(cloneUrl);
        Path userDir = storageRoot.resolve("user-" + userId).normalize();
        Path finalDir = userDir.resolve("repo-" + githubRepoId).normalize();
        if (!userDir.startsWith(storageRoot) || !finalDir.startsWith(storageRoot)) {
            throw new SecurityException("Unsafe repository storage path");
        }
        Files.createDirectories(userDir);
        if (Files.isDirectory(finalDir.resolve(".git"))) return finalDir;
        if (Files.exists(finalDir)) throw new IOException("Destination exists but is not a valid clone");

        Path tempDir = userDir.resolve(".tmp-repo-" + githubRepoId + "-" + UUID.randomUUID()).normalize();
        if (!tempDir.startsWith(storageRoot)) throw new SecurityException("Unsafe temporary path");
        try {
            UsernamePasswordCredentialsProvider credentials =
                new UsernamePasswordCredentialsProvider("x-access-token", accessToken);
            try (Git ignored = Git.cloneRepository()
                    .setURI(cloneUrl)
                    .setDirectory(tempDir.toFile())
                    .setCredentialsProvider(credentials)
                    .setDepth(cloneDepth)
                    .setTimeout(45)
                    .call()) {
                // Clone succeeded. The repository is closed before moving it.
            }
            try {
                Files.move(tempDir, finalDir, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(tempDir, finalDir);
            }
            return finalDir;
        } catch (Exception ex) {
            deleteDirectoryQuietly(tempDir);
            throw ex;
        }
    }

    private void validateGitHubUrl(String value) {
        try {
            java.net.URI uri = java.net.URI.create(value);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null ||
                    !(uri.getHost().equalsIgnoreCase("github.com") || uri.getHost().equalsIgnoreCase("www.github.com")) ||
                    uri.getUserInfo() != null) {
                throw new IllegalArgumentException("Only HTTPS GitHub clone URLs are allowed");
            }
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid GitHub clone URL", ex);
        }
    }

    private void deleteDirectoryQuietly(Path path) {
        if (!Files.exists(path)) return;
        try (var walk = Files.walk(path)) {
            walk.sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (IOException ignored) { }
            });
        } catch (IOException ignored) { }
    }
}
