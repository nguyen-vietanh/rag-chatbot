package com.rag_chatbot.rag_chatbot_backend.config;

import java.util.List;

import org.springframework.ai.tokenizer.JTokkitTokenCountEstimator;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.rag_chatbot.rag_chatbot_backend.service.document.RecursiveTextSplitter;

@Configuration
public class DocumentChunkingConfig {
    
    private static final int CHUNK_SIZE_TOKENS = 512;
    private static final int CHUNK_OVERLAP_TOKENS = 102;
    private static final List<String> SEPARATORS = List.of("\n\n", "\n", ". ", "? ", "! ", "; ", ", ", " ");

    @Bean
    public TextSplitter documentTextSplitter() {
        return new RecursiveTextSplitter(new JTokkitTokenCountEstimator(), SEPARATORS, CHUNK_SIZE_TOKENS, CHUNK_OVERLAP_TOKENS);
    }
}
