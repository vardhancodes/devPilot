package devPilot.backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import devPilot.backend.dto.RepositoryResponse;
import devPilot.backend.entity.IndexStatus;
import devPilot.backend.entity.Repository;
import devPilot.backend.exceptions.NotFoundException;
import devPilot.backend.repository.RepositoryRepository;
import devPilot.backend.services.github.GithubApiClient;

@ExtendWith(MockitoExtension.class)
class RepoServiceTest {

    @Mock
    private RepositoryRepository repositoryRepository;

    @Mock
    private UserService userService;

    @Mock
    private GithubApiClient gitHubApiClient;

    @InjectMocks
    private RepoService repoService;

    @Test
    void testRequireOwnedSuccess() {
        UUID repoId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Repository repo = new Repository();
        repo.setId(repoId);
        repo.setUserId(userId);
        repo.setFullName("octocat/Hello-World");

        when(repositoryRepository.findByIdAndUserId(repoId, userId)).thenReturn(Optional.of(repo));

        Repository result = repoService.requireOwned(repoId, userId);
        assertNotNull(result);
        assertEquals("octocat/Hello-World", result.getFullName());
    }

    @Test
    void testRequireOwnedNotFound() {
        UUID repoId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(repositoryRepository.findByIdAndUserId(repoId, userId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> repoService.requireOwned(repoId, userId));
    }

    @Test
    void testToResponse() {
        Repository repo = new Repository();
        repo.setId(UUID.randomUUID());
        repo.setFullName("owner/repo");
        repo.setOwner("owner");
        repo.setName("repo");
        repo.setIndexStatus(IndexStatus.READY);

        RepositoryResponse res = repoService.toResponse(repo);
        assertEquals("owner/repo", res.fullName());
        assertEquals("owner", res.owner());
        assertEquals(IndexStatus.READY, res.indexStatus());
    }
}
