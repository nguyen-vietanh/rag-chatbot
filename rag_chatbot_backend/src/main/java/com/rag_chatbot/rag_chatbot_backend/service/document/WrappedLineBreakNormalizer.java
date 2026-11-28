package com.rag_chatbot.rag_chatbot_backend.service.document;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentTransformer;
import org.springframework.stereotype.Component;

@Component
public class WrappedLineBreakNormalizer implements DocumentTransformer {

    private static final Pattern WRAPPED_LINE_BREAK = Pattern.compile("(?<=[^.!?:;\\s])[ \\t]*\\n\\s*\\n\\s*(?=\\p{Ll})");

    @Override
    public List<Document> apply(List<Document> documents) {
        return documents.stream()
            .map(document -> this.normalize(document))
            .toList();
    }

    private Document normalize(Document document) {
        String normalizedText = WRAPPED_LINE_BREAK.matcher(document.getText()).replaceAll(" ");
        return document.mutate().text(normalizedText).build();
    }
}
