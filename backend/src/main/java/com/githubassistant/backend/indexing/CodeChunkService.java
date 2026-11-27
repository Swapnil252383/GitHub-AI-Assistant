package com.githubassistant.backend.indexing;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class CodeChunkService {
    public List<CodeChunk> chunk(String content, int chunkLines, int overlapLines) {
        String[] lines = content.split("\\R", -1);
        List<CodeChunk> chunks = new ArrayList<>();
        int start = 0;
        while (start < lines.length) {
            int end = Math.min(lines.length, start + chunkLines);
            String text = String.join("\n", java.util.Arrays.copyOfRange(lines, start, end));
            if (!text.isBlank()) chunks.add(new CodeChunk(text, start + 1, end));
            if (end == lines.length) break;
            start = Math.max(start + 1, end - overlapLines);
        }
        return chunks;
    }
}
