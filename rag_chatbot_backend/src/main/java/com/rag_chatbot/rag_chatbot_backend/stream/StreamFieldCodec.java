package com.rag_chatbot.rag_chatbot_backend.stream;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class StreamFieldCodec {

    private static final String SEPARATOR = ",";

    public static String joinPaths(List<Path> paths) {
        return paths.stream().map(path -> path.toString()).collect(Collectors.joining(SEPARATOR));
    }

    public static List<Path> splitPaths(String joinedPaths) {
        return Arrays.stream(joinedPaths.split(SEPARATOR)).map(Path::of).toList();
    }

    public static String joinIds(List<Long> ids) {
        return ids.stream().map(String::valueOf).collect(Collectors.joining(SEPARATOR));
    }

    public static List<Long> splitIds(String joinedIds) {
        return Arrays.stream(joinedIds.split(SEPARATOR)).map(Long::valueOf).toList();
    }
}
