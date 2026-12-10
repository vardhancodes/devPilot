package devPilot.backend.services.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;

import devPilot.backend.dto.CitationDto;
import tools.jackson.databind.json.JsonMapper;

class CitationMapperTest {

    private CitationMapper citationMapper;

    @BeforeEach
    void setUp() {
        citationMapper = new CitationMapper(new JsonMapper());
    }

    @Test
    void testFromDocument() {
        Document doc = new Document("code snippet", Map.of(
                "filePath", "src/Main.java",
                "startLine", 10,
                "endLine", 25,
                "language", "java"));

        CitationDto citation = citationMapper.fromDocument(doc);
        assertNotNull(citation);
        assertEquals("src/Main.java", citation.filePath());
        assertEquals(10, citation.startLine());
        assertEquals(25, citation.endLine());
        assertEquals("java", citation.language());
    }

    @Test
    void testJsonRoundTrip() {
        List<CitationDto> citations = List.of(
                new CitationDto("src/App.tsx", 1, 50, "typescript"),
                new CitationDto("src/styles.css", null, null, "css"));

        String json = citationMapper.toJson(citations);
        assertNotNull(json);
        assertTrue(json.contains("src/App.tsx"));

        List<CitationDto> parsed = citationMapper.fromJson(json);
        assertEquals(2, parsed.size());
        assertEquals("src/App.tsx", parsed.get(0).filePath());
        assertEquals(1, parsed.get(0).startLine());
        assertEquals(50, parsed.get(0).endLine());
        assertEquals("src/styles.css", parsed.get(1).filePath());
    }

    @Test
    void testMalformedJsonReturnsEmptyList() {
        assertTrue(citationMapper.fromJson(null).isEmpty());
        assertTrue(citationMapper.fromJson("").isEmpty());
        assertTrue(citationMapper.fromJson("invalid json text").isEmpty());
    }
}
