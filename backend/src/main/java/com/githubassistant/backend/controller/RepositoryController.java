package com.githubassistant.backend.controller;

import com.githubassistant.backend.dto.RepositoryStatusResponse;
import com.githubassistant.backend.dto.SyncAcceptedResponse;
import com.githubassistant.backend.service.RepositorySyncService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/repositories")
public class RepositoryController {
    private final RepositorySyncService syncService;
    public RepositoryController(RepositorySyncService syncService) { this.syncService = syncService; }

    @GetMapping
    public List<RepositoryStatusResponse> connected(Authentication authentication) {
        return syncService.listConnected(githubId(authentication));
    }

    @PostMapping("/{githubRepoId}/sync")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public SyncAcceptedResponse sync(@PathVariable Long githubRepoId, Authentication authentication) {
        return syncService.startSync(githubRepoId, githubId(authentication), authentication);
    }

    @GetMapping("/{githubRepoId}/status")
    public RepositoryStatusResponse status(@PathVariable Long githubRepoId, Authentication authentication) {
        return syncService.status(githubRepoId, githubId(authentication));
    }

    private String githubId(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof OAuth2User user)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "GitHub login is required");
        }
        Object id = user.getAttribute("id");
        if (id == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "GitHub ID is missing");
        return id.toString();
    }
}
