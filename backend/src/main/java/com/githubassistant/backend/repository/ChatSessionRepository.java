package com.githubassistant.backend.repository;

import com.githubassistant.backend.entity.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {
    List<ChatSession> findAllByUser_IdAndRepository_GithubRepoIdOrderByUpdatedAtDesc(Long userId, Long githubRepoId);
    Optional<ChatSession> findByIdAndUser_Id(Long id, Long userId);
    Optional<ChatSession> findByIdAndUser_GithubId(Long id, String githubId);
}
