package com.githubassistant.backend.repository;

import com.githubassistant.backend.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findAllBySession_IdOrderByCreatedAtAsc(Long sessionId);
}
