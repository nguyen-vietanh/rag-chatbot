package com.rag_chatbot.rag_chatbot_backend.service.document;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.ai.tokenizer.TokenCountEstimator;
import org.springframework.ai.transformer.splitter.TextSplitter;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

public class RecursiveTextSplitter extends TextSplitter {

    private static final String CHARACTER_SEPARATOR = "";

    private final TokenCountEstimator tokenCountEstimator;
    private final List<String> separators;
    private final int chunkSize;
    private final int chunkOverlap;

    public RecursiveTextSplitter(TokenCountEstimator tokenCountEstimator, List<String> separators, int chunkSize, int chunkOverlap) {
        if (chunkSize <= 0 || chunkOverlap < 0 || chunkOverlap >= chunkSize) {
            throw new IllegalArgumentException("require 0 <= chunkOverlap < chunkSize, got chunkSize=" + chunkSize + ", chunkOverlap=" + chunkOverlap);
        }
        this.tokenCountEstimator = tokenCountEstimator;
        this.separators = withCharacterFallback(separators);
        this.chunkSize = chunkSize;
        this.chunkOverlap = chunkOverlap;
    }

    @Override
    protected List<String> splitText(String text) {
        if (text.isBlank()) {
            return List.of();
        }
        return this.mergePieces(this.splitIntoPieces(text, this.separators));
    }

    private List<TextPiece> splitIntoPieces(String text, List<String> remainingSeparators) {
        int tokenCount = this.tokenCountEstimator.estimate(text);
        if (tokenCount <= this.chunkSize) {
            return List.of(new TextPiece(text, tokenCount));
        }
        String separator = remainingSeparators.getFirst();
        List<String> finerSeparators = remainingSeparators.subList(1, remainingSeparators.size());
        List<TextPiece> pieces = new ArrayList<>();
        for (String part : splitKeepingSeparator(text, separator)) {
            pieces.addAll(this.splitIntoPieces(part, finerSeparators));
        }
        return pieces;
    }

    private List<String> mergePieces(List<TextPiece> pieces) {
        List<String> chunks = new ArrayList<>();
        Deque<TextPiece> window = new ArrayDeque<>();
        int windowTokenCount = 0;
        for (TextPiece piece : pieces) {
            if (!window.isEmpty() && windowTokenCount + piece.getTokenCount() > this.chunkSize) {
                addChunk(chunks, window);
                windowTokenCount = this.shrinkToOverlap(window, windowTokenCount, piece.getTokenCount());
            }
            window.addLast(piece);
            windowTokenCount += piece.getTokenCount();
        }
        addChunk(chunks, window);
        return chunks;
    }

    private int shrinkToOverlap(Deque<TextPiece> window, int windowTokenCount, int incomingTokenCount) {
        int remainingTokenCount = windowTokenCount;
        while (!window.isEmpty()
                && (remainingTokenCount > this.chunkOverlap || remainingTokenCount + incomingTokenCount > this.chunkSize)) {
            remainingTokenCount -= window.removeFirst().getTokenCount();
        }
        return remainingTokenCount;
    }

    private static void addChunk(List<String> chunks, Deque<TextPiece> window) {
        String chunk = window.stream().map(textPiece -> textPiece.getText()).collect(Collectors.joining()).strip();
        if (!chunk.isEmpty()) {
            chunks.add(chunk);
        }
    }

    private static List<String> splitKeepingSeparator(String text, String separator) {
        if (separator.equals(CHARACTER_SEPARATOR)) {
            return text.codePoints().mapToObj(Character::toString).toList();
        }
        return List.of(text.split("(?<=" + Pattern.quote(separator) + ")"));
    }

    private static List<String> withCharacterFallback(List<String> separators) {
        if (separators.contains(CHARACTER_SEPARATOR)) {
            return List.copyOf(separators);
        }
        List<String> separatorsWithFallback = new ArrayList<>(separators);
        separatorsWithFallback.add(CHARACTER_SEPARATOR);
        return List.copyOf(separatorsWithFallback);
    }

    @Getter
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    private class TextPiece {
        String text;
        int tokenCount;
    }
    
}
