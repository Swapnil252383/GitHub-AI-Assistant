package com.githubassistant.backend.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class UserTest {

    @Test
    void defaultConstructorAndAccessorsWork() {
        User user = new User();
        LocalDateTime createdAt = LocalDateTime.of(2026, 11, 27, 12, 0);

        user.setId(42L);
        user.setGithubId("github-123");
        user.setUsername("octocat");
        user.setEmail("octocat@example.com");
        user.setAvatarUrl("https://example.com/avatar.png");
        user.setCreatedAt(createdAt);

        assertEquals(42L, user.getId());
        assertEquals("github-123", user.getGithubId());
        assertEquals("octocat", user.getUsername());
        assertEquals("octocat@example.com", user.getEmail());
        assertEquals("https://example.com/avatar.png", user.getAvatarUrl());
        assertEquals(createdAt, user.getCreatedAt());
    }

    @Test
    void prePersistSetsCreatedAtOnlyWhenMissing() {
        User user = new User();
        assertNull(user.getCreatedAt());

        user.onCreate();
        assertNotNull(user.getCreatedAt());

        LocalDateTime original = user.getCreatedAt();
        user.onCreate();
        assertEquals(original, user.getCreatedAt());
    }
}
