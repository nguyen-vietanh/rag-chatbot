package com.rag_chatbot.rag_chatbot_backend.event;

import java.util.Map;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.rag_chatbot.rag_chatbot_backend.constant.RedisStream;
import com.rag_chatbot.rag_chatbot_backend.service.document.LocalStorageService;
import com.rag_chatbot.rag_chatbot_backend.stream.StreamFieldCodec;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UploadEventListener {

    StringRedisTemplate stringRedisTemplate;
    LocalStorageService localStorageService;
    
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUploadCommit(UploadEvent uploadEvent) {
        this.stringRedisTemplate.opsForStream()
            .add(RedisStream.DOCUMENT_INGESTION, Map.of(
                RedisStream.FIELD_DOCUMENT_PATHS, StreamFieldCodec.joinPaths(uploadEvent.getSavedDocumentPaths())
            ));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_ROLLBACK)
    public void handleUploadRollback(UploadEvent uploadEvent) {
        this.localStorageService.deleteDocuments(uploadEvent.getSavedDocumentPaths());
    }
}
