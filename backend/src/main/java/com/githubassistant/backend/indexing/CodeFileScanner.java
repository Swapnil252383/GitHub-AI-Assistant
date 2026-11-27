package com.githubassistant.backend.indexing;

import org.springframework.stereotype.Service;
import java.io.IOException;
import java.nio.file.*;
import java.util.Set;
import java.util.stream.Stream;

@Service
public class CodeFileScanner {
    private static final Set<String> ALLOWED = Set.of(".java", ".js", ".jsx", ".ts", ".tsx", ".py", ".go", ".cs", ".sql", ".html", ".css", ".md", ".xml", ".json", ".yml", ".yaml", ".properties", ".kt", ".sh");
    private static final Set<String> IGNORED_DIRS = Set.of(".git", "node_modules", "target", "build", "dist", ".idea", ".venv", "venv", "__pycache__");

    public Stream<Path> scan(Path root) throws IOException {
        Path realRoot = root.toRealPath(LinkOption.NOFOLLOW_LINKS);
        return Files.walk(realRoot).filter(path -> {
            if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS) || Files.isSymbolicLink(path)) return false;
            Path relative = realRoot.relativize(path);
            for (Path part : relative) if (IGNORED_DIRS.contains(part.toString())) return false;
            String name = path.getFileName().toString().toLowerCase();
            int dot = name.lastIndexOf('.');
            return dot >= 0 && ALLOWED.contains(name.substring(dot)) && !name.endsWith(".min.js") && !name.equals(".env");
        });
    }
}
