package com.rag_chatbot.rag_chatbot_backend.service.document;

import java.nio.file.Path;
import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentReader;
import org.springframework.ai.document.DocumentTransformer;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;

import com.rag_chatbot.rag_chatbot_backend.constant.DocumentStatus;
import com.rag_chatbot.rag_chatbot_backend.constant.VectorStoreMetadata;
import com.rag_chatbot.rag_chatbot_backend.entity.DocumentMetadata;
import com.rag_chatbot.rag_chatbot_backend.repository.DocumentMetadataRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DocumentIngestionService {

    VectorStore vectorStore;
    DocumentMetadataRepository documentMetadataRepository;

    public void processDocuments(List<Path> savedDocumentPaths) {
        for(Path savedDocumentPath : savedDocumentPaths) {
            this.processDocument(savedDocumentPath);
        }
    }

    public void removeDocumentChunks(List<Long> documentIds) {
        if (documentIds.isEmpty()) {
            return;
        }
        this.vectorStore.delete(DocumentVectorFilterUtils.createDocumentIdFilter(documentIds));
    }

    private void processDocument(Path savedDocumentPath) {
        String uniqueName = savedDocumentPath.getFileName().toString();
        List<Document> parsedDocument = null;
        List<Document> chunkedDocument = null;

        try {
            DocumentReader documentReader = new TikaDocumentReader(new FileSystemResource(savedDocumentPath));
            parsedDocument = documentReader.read();
        } catch (RuntimeException runtimeException) {
            log.error("parse document failed", runtimeException);
            this.documentMetadataRepository.updateStatusByUniqueName(uniqueName, DocumentStatus.PARSED_FAILED);
            return;
        }

        try {
            DocumentTransformer documentTransformer = TokenTextSplitter.builder().build();
            chunkedDocument = documentTransformer.transform(parsedDocument);
        } catch (RuntimeException runtimeException) {
            log.error("chunks document failed", runtimeException);
            this.documentMetadataRepository.updateStatusByUniqueName(uniqueName, DocumentStatus.CHUNK_FAILED);
            return;
        }
        
        try {
            this.ingestDocument(chunkedDocument, uniqueName);
        } catch (RuntimeException runtimeException) {
            log.error("embed document failed", runtimeException);
            this.documentMetadataRepository.updateStatusByUniqueName(uniqueName, DocumentStatus.EMBED_FAILED);
            return;
        }
        
        this.documentMetadataRepository.updateStatusByUniqueName(uniqueName, DocumentStatus.READY);
    }

    private void ingestDocument(List<Document> chunkedDocument, String uniqueName) {
        DocumentMetadata documentMetadata = this.documentMetadataRepository.findByUniqueName(uniqueName)
            .orElseThrow(() -> new IllegalStateException("document metadata not found: " + uniqueName));
        chunkedDocument.forEach(chunk -> {
            chunk.getMetadata().put(VectorStoreMetadata.DOCUMENT_ID, String.valueOf(documentMetadata.getId()));
            chunk.getMetadata().put(VectorStoreMetadata.ORIGINAL_DOCUMENT_NAME, documentMetadata.getName());
        });
        this.vectorStore.add(chunkedDocument);
    }
}
