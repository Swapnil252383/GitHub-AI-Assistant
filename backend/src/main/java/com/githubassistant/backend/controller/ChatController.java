package com.githubassistant.backend.controller;

import com.githubassistant.backend.chat.RagChatService;
import com.githubassistant.backend.dto.*;
import com.githubassistant.backend.entity.ChatMessage;
import com.githubassistant.backend.entity.ChatSession;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.Disposable;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@RestController
public class ChatController {
    private final RagChatService chatService;
    public ChatController(RagChatService chatService) { this.chatService = chatService; }

    @PostMapping("/api/repositories/{githubRepoId}/sessions")
    @ResponseStatus(HttpStatus.CREATED)
    public ChatSessionResponse create(@PathVariable Long githubRepoId, @Valid @RequestBody CreateSessionRequest request, Authentication auth) {
        ChatSession session = chatService.createSession(githubRepoId, githubId(auth), request.title());
        return new ChatSessionResponse(session.getId(), githubRepoId, session.getTitle(), session.getCreatedAt(), session.getUpdatedAt());
    }

    @GetMapping("/api/repositories/{githubRepoId}/sessions")
    public List<ChatSessionResponse> list(@PathVariable Long githubRepoId, Authentication auth) {
        return chatService.listSessions(githubRepoId, githubId(auth)).stream()
            .map(s -> new ChatSessionResponse(s.getId(), githubRepoId, s.getTitle(), s.getCreatedAt(), s.getUpdatedAt())).toList();
    }

    @GetMapping("/api/sessions/{sessionId}/messages")
    public List<ChatMessageResponse> messages(@PathVariable Long sessionId, Authentication auth) {
        return chatService.listMessages(sessionId, githubId(auth)).stream()
            .map(m -> new ChatMessageResponse(m.getId(), m.getRole(), m.getContent(), m.getCreatedAt(), List.of())).toList();
    }

    @PostMapping("/api/sessions/{sessionId}/messages")
    public ChatMessageResponse ask(@PathVariable Long sessionId, @Valid @RequestBody ChatRequest request, Authentication auth) {
        return chatService.ask(sessionId, githubId(auth), request.message());
    }

    @PostMapping(value = "/api/sessions/{sessionId}/messages/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@PathVariable Long sessionId, @Valid @RequestBody ChatRequest request, Authentication auth) {
        StringBuilder aggregate = new StringBuilder();
        List<ChatMessageResponse.SourceCitation> sources = new ArrayList<>();
        SseEmitter emitter = new SseEmitter(120_000L);
        AtomicReference<Disposable> subscription = new AtomicReference<>();
        subscription.set(chatService.stream(sessionId, githubId(auth), request.message(), aggregate, sources).subscribe(
            token -> send(emitter, "token", token),
            error -> emitter.completeWithError(error),
            () -> {
                try {
                    emitter.send(SseEmitter.event().name("sources").data(sources));
                    emitter.send(SseEmitter.event().name("done").data("complete"));
                    emitter.complete();
                } catch (IOException ex) { emitter.completeWithError(ex); }
            }
        ));
        emitter.onCompletion(() -> { Disposable d = subscription.get(); if (d != null) d.dispose(); });
        emitter.onTimeout(() -> { Disposable d = subscription.get(); if (d != null) d.dispose(); emitter.complete(); });
        return emitter;
    }

    private void send(SseEmitter emitter, String event, Object data) {
        try { emitter.send(SseEmitter.event().name(event).data(data)); }
        catch (IOException ex) { emitter.completeWithError(ex); }
    }

    private String githubId(Authentication auth) {
        if (auth == null || !(auth.getPrincipal() instanceof OAuth2User user) || user.getAttribute("id") == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "GitHub login required");
        return user.getAttribute("id").toString();
    }
}
