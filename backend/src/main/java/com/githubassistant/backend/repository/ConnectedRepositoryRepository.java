package com.githubassistant.backend.repository;

import com.githubassistant.backend.entity.ConnectedRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ConnectedRepositoryRepository extends JpaRepository<ConnectedRepository, Long> {
    Optional<ConnectedRepository> findByUser_IdAndGithubRepoId(Long userId, Long githubRepoId);
    List<ConnectedRepository> findAllByUser_IdOrderByNameAsc(Long userId);
}
