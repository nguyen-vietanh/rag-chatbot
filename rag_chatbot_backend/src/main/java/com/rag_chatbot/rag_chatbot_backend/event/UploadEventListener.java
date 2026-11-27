package com.rag_chatbot.rag_chatbot_backend.event;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.rag_chatbot.rag_chatbot_backend.service.document.DocumentIngestionService;
import com.rag_chatbot.rag_chatbot_backend.service.document.LocalStorageService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadEventListener {

    DocumentIngestionService documentIngestionService;
    LocalStorageService localStorageService;
    
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUploadCommit(UploadEvent uploadEvent) {
        this.documentIngestionService.processDocuments(uploadEvent.getSavedDocumentPaths());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_ROLLBACK)
    public void handleUploadRollback(UploadEvent uploadEvent) {
        this.localStorageService.deleteDocuments(uploadEvent.getSavedDocumentPaths());
    }
}
