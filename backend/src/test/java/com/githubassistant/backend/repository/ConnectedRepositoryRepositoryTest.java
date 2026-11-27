package com.githubassistant.backend.repository;

import com.githubassistant.backend.entity.ConnectedRepository;
import com.githubassistant.backend.entity.RepositorySyncStatus;
import com.githubassistant.backend.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:connected-repositories;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ConnectedRepositoryRepositoryTest {

    @Autowired
    private ConnectedRepositoryRepository connectedRepositoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void savesAndFindsRepositoryByUserAndGithubIdWithLazyUserRelationship() {
        User user = saveUser("github-user-1");
        ConnectedRepository repository = saveRepository(user, 501L, "octocat/hello-world");

        ConnectedRepository found = connectedRepositoryRepository
                .findByUser_IdAndGithubRepoId(user.getId(), 501L).orElseThrow();

        assertEquals(repository.getId(), found.getId());
        assertEquals(RepositorySyncStatus.NOT_SYNCED, found.getStatus());
        assertNotNull(found.getUser());
        assertEquals(user.getId(), found.getUser().getId());
        assertTrue(connectedRepositoryRepository.findAllByUser_Id(user.getId()).contains(found));
    }

    @Test
    void preventsDuplicateGithubRepositoryForSameUser() {
        User user = saveUser("github-user-2");
        saveRepository(user, 777L, "octocat/hello-world");

        ConnectedRepository duplicate = repository(user, 777L, "octocat/hello-world");
        assertThrows(DataIntegrityViolationException.class,
                () -> connectedRepositoryRepository.saveAndFlush(duplicate));
    }

    @Test
    void allowsSameGithubRepositoryForDifferentUsers() {
        User firstUser = saveUser("github-user-3");
        User secondUser = saveUser("github-user-4");

        saveRepository(firstUser, 888L, "octocat/hello-world");
        saveRepository(secondUser, 888L, "octocat/hello-world");

        assertEquals(1, connectedRepositoryRepository.findAllByUser_Id(firstUser.getId()).size());
        assertEquals(1, connectedRepositoryRepository.findAllByUser_Id(secondUser.getId()).size());
    }

    private User saveUser(String githubId) {
        User user = new User();
        user.setGithubId(githubId);
        user.setUsername(githubId);
        return userRepository.saveAndFlush(user);
    }

    private ConnectedRepository saveRepository(User user, Long githubRepoId, String fullName) {
        return connectedRepositoryRepository.saveAndFlush(repository(user, githubRepoId, fullName));
    }

    private ConnectedRepository repository(User user, Long githubRepoId, String fullName) {
        ConnectedRepository repository = new ConnectedRepository();
        repository.setGithubRepoId(githubRepoId);
        repository.setName(fullName.substring(fullName.indexOf('/') + 1));
        repository.setFullName(fullName);
        repository.setOwner(fullName.substring(0, fullName.indexOf('/')));
        repository.setIsPrivate(false);
        repository.setSize(10L);
        repository.setUser(user);
        return repository;
    }
}
