package com.githubassistant.backend.repository;

import com.githubassistant.backend.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void savesAndFindsUserByIdGithubIdAndUsername() {
        User user = new User();
        user.setGithubId("github-123");
        user.setUsername("octocat");
        user.setEmail("octocat@example.com");

        User saved = userRepository.saveAndFlush(user);

        assertNotNull(saved.getId());
        assertNotNull(saved.getCreatedAt());
        assertEquals(saved.getId(), userRepository.findById(saved.getId()).orElseThrow().getId());
        assertEquals(saved.getId(), userRepository.findByGithubId("github-123").orElseThrow().getId());
        assertEquals(saved.getId(), userRepository.findByUsername("octocat").orElseThrow().getId());
    }

    @Test
    void rejectsDuplicateGithubIds() {
        User first = new User();
        first.setGithubId("duplicate-id");
        first.setUsername("first-user");
        userRepository.saveAndFlush(first);

        User duplicate = new User();
        duplicate.setGithubId("duplicate-id");
        duplicate.setUsername("second-user");

        assertThrows(DataIntegrityViolationException.class, () -> userRepository.saveAndFlush(duplicate));
    }
}
