package devPilot.backend.services.indexing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CodeFileFilterTest {

    private CodeFileFilter filter;

    @BeforeEach
    void setUp() {
        filter = new CodeFileFilter();
    }

    @Test
    void testEligibleSourceFiles() {
        long maxSize = 100_000L;
        assertTrue(filter.isEligible("src/main/java/App.java", 1000, maxSize));
        assertTrue(filter.isEligible("client/app/page.tsx", 2000, maxSize));
        assertTrue(filter.isEligible("server/main.go", 1500, maxSize));
        assertTrue(filter.isEligible("lib/script.py", 500, maxSize));
        assertTrue(filter.isEligible("Dockerfile", 300, maxSize));
        assertTrue(filter.isEligible("Makefile", 400, maxSize));
        assertTrue(filter.isEligible("config.yaml", 600, maxSize));
    }

    @Test
    void testFilteredDirectories() {
        long maxSize = 100_000L;
        assertFalse(filter.isEligible("node_modules/react/index.js", 500, maxSize));
        assertFalse(filter.isEligible(".git/config", 500, maxSize));
        assertFalse(filter.isEligible(".next/static/bundle.js", 500, maxSize));
        assertFalse(filter.isEligible("target/classes/App.class", 500, maxSize));
        assertFalse(filter.isEligible("dist/index.js", 500, maxSize));
        assertFalse(filter.isEligible("vendor/bundle.js", 500, maxSize));
    }

    @Test
    void testFilteredLockFilesAndHiddenFiles() {
        long maxSize = 100_000L;
        assertFalse(filter.isEligible("package-lock.json", 1000, maxSize));
        assertFalse(filter.isEligible("yarn.lock", 1000, maxSize));
        assertFalse(filter.isEligible("cargo.lock", 1000, maxSize));
        assertFalse(filter.isEligible(".env", 100, maxSize));
        assertFalse(filter.isEligible("src/.secret.js", 100, maxSize));
    }

    @Test
    void testFileSizeLimit() {
        long maxSize = 5000L;
        assertTrue(filter.isEligible("src/main.ts", 4999, maxSize));
        assertFalse(filter.isEligible("src/main.ts", 5001, maxSize));
    }

    @Test
    void testLanguageDetection() {
        assertEquals("java", filter.detectLanguage("src/App.java"));
        assertEquals("py", filter.detectLanguage("main.py"));
        assertEquals("tsx", filter.detectLanguage("components/chat.tsx"));
        assertEquals("dockerfile", filter.detectLanguage("docker/Dockerfile"));
        assertEquals("makefile", filter.detectLanguage("Makefile"));
        assertEquals("text", filter.detectLanguage("LICENSE"));
    }
}
