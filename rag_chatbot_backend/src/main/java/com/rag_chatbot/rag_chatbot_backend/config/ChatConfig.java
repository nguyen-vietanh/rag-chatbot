package com.rag_chatbot.rag_chatbot_backend.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.redis.RedisVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;

import com.rag_chatbot.rag_chatbot_backend.constant.VectorStoreMetadata;

import redis.clients.jedis.RedisClient;

@Configuration
public class ChatConfig {

    private static final String VECTOR_INDEX_NAME = "conversation-document-index";
    private static final String VECTOR_KEY_PREFIX = "conversation-document:";


    @Bean
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder, VectorStore vectorStore/*, ChatMemory chatMemory*/) {
        return chatClientBuilder
            .defaultSystem("""
                Always format your answer in GitHub-flavored Markdown.
                Use headings, bullet lists, numbered lists, tables and bold text where they improve readability.
                Put code in fenced code blocks with a language tag.
                Do not wrap the whole answer in a single code block.
                """)
            .defaultAdvisors(
                new SimpleLoggerAdvisor(),
                // MessageChatMemoryAdvisor.builder(chatMemory).build(),
                QuestionAnswerAdvisor.builder(vectorStore)
                    .build()
            )
            .build();
    }

    @Bean
    public RedisVectorStore redisVectorStore(JedisConnectionFactory jedisConnectionFactory, EmbeddingModel embeddingModel) {
        RedisClient redisClient = RedisClient.builder()
            .hostAndPort(jedisConnectionFactory.getHostName(), jedisConnectionFactory.getPort())
            .build();
        return RedisVectorStore.builder(redisClient, embeddingModel)
            .indexName(VECTOR_INDEX_NAME)
            .prefix(VECTOR_KEY_PREFIX)
            .metadataFields(
                RedisVectorStore.MetadataField.tag(VectorStoreMetadata.DOCUMENT_ID),
                RedisVectorStore.MetadataField.text(VectorStoreMetadata.ORIGINAL_DOCUMENT_NAME)
            )
            .initializeSchema(true)
            .build();
    }

}
