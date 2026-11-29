package com.rag_chatbot.rag_chatbot_backend.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.rag.preretrieval.query.transformation.CompressionQueryTransformer;
import org.springframework.ai.rag.preretrieval.query.transformation.QueryTransformer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QueryRewritingConfig {

    private static final PromptTemplate QUERY_REWRITE_PROMPT_TEMPLATE = new PromptTemplate("""
        You turn the latest user message into a search query for a vector store of Vietnamese documents.

        Rules:
        - Use the conversation history to resolve references such as "cái đó", "như vậy", "còn ... thì sao",
          so the query can be understood without the history.
        - Write the query in Vietnamese, even if the user wrote in another language.
        - Prefer the formal, official terminology that the documents would use over colloquial wording.
        - Keep every specific detail from the message: numbers, names, years, types.
        - Do not answer the question. Do not add facts that are not in the history or the message.
        - If the message needs no document at all (greetings, thanks), return it unchanged.
        - Return only the query on a single line, without quotes or explanations.

        Conversation history:
        {history}

        Latest user message:
        {query}

        Search query:
        """);

    @Bean
    public QueryTransformer queryRewriter(ChatClient.Builder chatClientBuilder) {
        return CompressionQueryTransformer.builder()
            .chatClientBuilder(chatClientBuilder)
            .promptTemplate(QUERY_REWRITE_PROMPT_TEMPLATE)
            .build();
    }
}
