package devPilot.backend.services.ai;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ChatPromptBuilderTest {

    private ChatPromptBuilder builder;

    @BeforeEach
    void setUp() {
        builder = new ChatPromptBuilder();
    }

    @Test
    void testSystemPromptContainsRepoName() {
        String prompt = builder.systemPrompt("octocat/Hello-World");
        assertTrue(prompt.contains("octocat/Hello-World"));
        assertTrue(prompt.contains("ONLY the provided code context"));
    }

    @Test
    void testUserPromptFormatsContextAndQuestion() {
        String prompt = builder.userPrompt("// snippet", "How does auth work?");
        assertTrue(prompt.contains("// snippet"));
        assertTrue(prompt.contains("How does auth work?"));
    }
}
