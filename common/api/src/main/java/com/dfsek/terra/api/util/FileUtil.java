package com.dfsek.terra.api.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.function.Function.identity;


public class FileUtil {
    public static Map<String, Path> filesWithExtension(Path start, String... extensions) throws IOException {
        if(Files.notExists(start) || !Files.isDirectory(start)) return Collections.emptyMap();
        try(Stream<Path> paths = Files.walk(start)) {
            return paths
                .filter(Files::isRegularFile)
                .filter(p -> Arrays.stream(extensions).anyMatch(e -> p.getFileName().toString().endsWith(e)))
                .collect(Collectors.toMap(p -> start.relativize(p).toString(), identity()));
        }
    }

    public static String fileName(String path) {
        String normalized = path.replace('\\', '/');
        int lastSlash = normalized.lastIndexOf('/');
        int lastDot = normalized.lastIndexOf('.');
        int start = lastSlash >= 0 ? lastSlash + 1 : 0;
        if(lastDot > start) {
            return normalized.substring(start, lastDot);
        }
        return normalized.substring(start);
    }
}
