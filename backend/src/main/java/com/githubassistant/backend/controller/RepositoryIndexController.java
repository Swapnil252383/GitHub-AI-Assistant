package com.githubassistant.backend.controller;

import com.githubassistant.backend.dto.RepositoryStatusResponse;
import com.githubassistant.backend.indexing.RepositoryIndexService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/repositories")
public class RepositoryIndexController {
    private final RepositoryIndexService indexService;
    public RepositoryIndexController(RepositoryIndexService indexService) { this.indexService = indexService; }

    @PostMapping("/{githubRepoId}/index")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public RepositoryStatusResponse index(@PathVariable Long githubRepoId, Authentication authentication) {
        if (!(authentication.getPrincipal() instanceof OAuth2User user) || user.getAttribute("id") == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "GitHub login required");
        return indexService.index(githubRepoId, user.getAttribute("id").toString());
    }
}
