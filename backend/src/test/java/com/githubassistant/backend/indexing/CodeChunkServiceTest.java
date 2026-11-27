package com.githubassistant.backend.indexing;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class CodeChunkServiceTest {
    private final CodeChunkService service = new CodeChunkService();

    @Test
    void createsOverlappingChunksAndLineRanges() {
        String source = String.join("\n", java.util.stream.IntStream.rangeClosed(1, 210)
                .mapToObj(i -> "line-" + i).toList());
        List<CodeChunk> chunks = service.chunk(source, 100, 15);
        assertEquals(3, chunks.size());
        assertEquals(1, chunks.get(0).startLine());
        assertEquals(100, chunks.get(0).endLine());
        assertEquals(86, chunks.get(1).startLine());
        assertEquals(185, chunks.get(1).endLine());
        assertEquals(171, chunks.get(2).startLine());
        assertEquals(210, chunks.get(2).endLine());
    }

    @Test
    void emptyContentProducesNoChunks() {
        assertTrue(service.chunk("", 100, 15).isEmpty());
    }
}
