package com.githubassistant.backend.controller;

import com.githubassistant.backend.dto.GitHubRepositoryDto;
import com.githubassistant.backend.github.GitHubService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/github")
public class GitHubRepositoryController {
    private final GitHubService githubService;
    public GitHubRepositoryController(GitHubService githubService) { this.githubService = githubService; }

    @GetMapping("/repos")
    public List<GitHubRepositoryDto> repositories(Authentication authentication) {
        return githubService.listRepositories(authentication);
    }
}
