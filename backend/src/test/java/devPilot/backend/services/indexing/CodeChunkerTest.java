package devPilot.backend.services.indexing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;

import devPilot.backend.services.ai.RagSettings;

class CodeChunkerTest {

    private CodeChunker chunker;

    @BeforeEach
    void setUp() {
        chunker = new CodeChunker(800, new CodeFileFilter());
    }

    @Test
    void testChunkEmptyOrNullReturnsEmpty() {
        assertTrue(chunker.chunkFile("repo-1", "App.java", null).isEmpty());
        assertTrue(chunker.chunkFile("repo-1", "App.java", "   ").isEmpty());
    }

    @Test
    void testChunkSingleFile() {
        String code = "public class App {\n    public static void main(String[] args) {\n        System.out.println(\"Hello\");\n    }\n}";
        List<Document> chunks = chunker.chunkFile("repo-123", "src/App.java", code);

        assertFalse(chunks.isEmpty());
        Document first = chunks.get(0);
        assertTrue(first.getText().contains("// File: src/App.java"));
        assertTrue(first.getText().contains("public class App"));
        assertEquals("repo-123", first.getMetadata().get(RagSettings.METADATA_REPO_ID));
        assertEquals("src/App.java", first.getMetadata().get("filePath"));
        assertEquals("java", first.getMetadata().get("language"));
        assertEquals(0, first.getMetadata().get("chunkIndex"));
    }
}
