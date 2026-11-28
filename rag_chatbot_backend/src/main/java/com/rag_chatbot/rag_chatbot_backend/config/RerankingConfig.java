package com.rag_chatbot.rag_chatbot_backend.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.postretrieval.document.DocumentPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.rag_chatbot.rag_chatbot_backend.service.retrieval.LlmReranker;

@Configuration
public class RerankingConfig {

    private static final int RERANKED_TOP_N = 5;

    @Bean
    public DocumentPostProcessor documentReranker(ChatClient.Builder chatClientBuilder) {
        return new LlmReranker(chatClientBuilder.build(), RERANKED_TOP_N);
    }
}
