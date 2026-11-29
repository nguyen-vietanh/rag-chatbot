package com.rag_chatbot.rag_chatbot_backend.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.postretrieval.document.DocumentPostProcessor;
import org.springframework.ai.rag.preretrieval.query.transformation.QueryTransformer;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.redis.RedisVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;

import com.rag_chatbot.rag_chatbot_backend.constant.VectorStoreMetadata;
import com.rag_chatbot.rag_chatbot_backend.service.retrieval.RerankingDocumentRetriever;

import redis.clients.jedis.RedisClient;

@Configuration
public class ChatConfig {

    private static final String VECTOR_INDEX_NAME = "conversation-document-index";
    private static final String VECTOR_KEY_PREFIX = "conversation-document:";
    private static final int RERANK_CANDIDATE_COUNT = 20;
    private static final double SIMILARITY_THRESHOLD = 0.7; // 0.0 -> 1.0
    private static final PromptTemplate CONTEXT_PROMPT_TEMPLATE = new PromptTemplate("""
        {query}

        Context information is below, surrounded by ---------------------

        ---------------------
        {context}
        ---------------------

        Given the context and provided history information and not prior knowledge,
        reply to the user comment. If the answer is not in the context, inform
        the user that you can't answer the question.
        """);


    @Bean
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder, VectorStore vectorStore,
            DocumentPostProcessor documentReranker, QueryTransformer queryRewriter) {
        return chatClientBuilder
            .defaultSystem("""
                Always format your answer in GitHub-flavored Markdown.
                Use headings, bullet lists, numbered lists, tables and bold text where they improve readability.
                Put code in fenced code blocks with a language tag.
                Do not wrap the whole answer in a single code block.
                """)
            .defaultAdvisors(
                RetrievalAugmentationAdvisor.builder()
                    .queryTransformers(queryRewriter)
                    .documentRetriever(new RerankingDocumentRetriever(
                        VectorStoreDocumentRetriever.builder()
                            .vectorStore(vectorStore)
                            .topK(RERANK_CANDIDATE_COUNT)
                            .similarityThreshold(SIMILARITY_THRESHOLD)
                            .build(),
                        documentReranker))
                    .queryAugmenter(ContextualQueryAugmenter.builder()
                        .promptTemplate(CONTEXT_PROMPT_TEMPLATE)
                        .build())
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
