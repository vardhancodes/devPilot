package devPilot.backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import devPilot.backend.dto.ChatSessionResponse;
import devPilot.backend.dto.CreateChatSessionRequest;
import devPilot.backend.entity.ChatSession;
import devPilot.backend.entity.IndexStatus;
import devPilot.backend.entity.Repository;
import devPilot.backend.exceptions.BadRequestException;
import devPilot.backend.exceptions.NotFoundException;
import devPilot.backend.repository.ChatMessageRepository;
import devPilot.backend.repository.ChatSessionRepository;
import devPilot.backend.services.ai.ChatPromptBuilder;
import devPilot.backend.services.ai.ChatStreamHandler;
import devPilot.backend.services.ai.CitationMapper;
import devPilot.backend.services.ai.CodeContextRetriever;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock
    private ChatSessionRepository chatSessionRepository;

    @Mock
    private ChatMessageRepository chatMessageRepository;

    @Mock
    private RepoService repoService;

    @Mock
    private CodeContextRetriever codeContextRetriever;

    @Mock
    private ChatPromptBuilder chatPromptBuilder;

    @Mock
    private ChatStreamHandler chatStreamHandler;

    @Mock
    private CitationMapper citationMapper;

    @InjectMocks
    private ChatService chatService;

    @Test
    void testCreateSessionRequiresReadyRepo() {
        UUID userId = UUID.randomUUID();
        UUID repoId = UUID.randomUUID();
        Repository repo = new Repository();
        repo.setId(repoId);
        repo.setIndexStatus(IndexStatus.INDEXING);

        when(repoService.requireOwned(repoId, userId)).thenReturn(repo);

        CreateChatSessionRequest request = new CreateChatSessionRequest(repoId, "Test Session");
        assertThrows(BadRequestException.class, () -> chatService.createSession(userId, request));
    }

    @Test
    void testCreateSessionSuccess() {
        UUID userId = UUID.randomUUID();
        UUID repoId = UUID.randomUUID();
        Repository repo = new Repository();
        repo.setId(repoId);
        repo.setIndexStatus(IndexStatus.READY);
        repo.setFullName("octocat/repo");

        ChatSession session = ChatSession.builder()
                .id(UUID.randomUUID())
                .userId(userId)
                .repositoryId(repoId)
                .title("My Chat")
                .build();

        when(repoService.requireOwned(repoId, userId)).thenReturn(repo);
        when(chatSessionRepository.save(any(ChatSession.class))).thenReturn(session);

        CreateChatSessionRequest request = new CreateChatSessionRequest(repoId, "My Chat");
        ChatSessionResponse res = chatService.createSession(userId, request);

        assertNotNull(res);
        assertEquals("My Chat", res.title());
        assertEquals(repoId, res.repositoryId());
    }

    @Test
    void testRequireSessionNotFound() {
        UUID userId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();

        when(chatSessionRepository.findByIdAndUserId(sessionId, userId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> chatService.requireSession(userId, sessionId));
    }
}
