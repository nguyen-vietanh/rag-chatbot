package com.rag_chatbot.rag_chatbot_backend.service.retrieval;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.postretrieval.document.DocumentPostProcessor;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RerankingDocumentRetriever implements DocumentRetriever {

    DocumentRetriever candidateRetriever;
    DocumentPostProcessor reranker;

    @Override
    public List<Document> retrieve(Query query) {
        log.debug("retrieve with rewritten query: {}", query.text());
        return this.reranker.process(query, this.candidateRetriever.retrieve(query));
    }
}
