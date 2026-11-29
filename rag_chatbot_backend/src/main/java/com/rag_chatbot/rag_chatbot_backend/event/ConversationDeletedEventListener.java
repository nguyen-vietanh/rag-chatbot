package com.rag_chatbot.rag_chatbot_backend.event;

import java.util.Map;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.rag_chatbot.rag_chatbot_backend.constant.RedisStream;
import com.rag_chatbot.rag_chatbot_backend.stream.StreamFieldCodec;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConversationDeletedEventListener {

    StringRedisTemplate stringRedisTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void removeConversationDocuments(ConversationDeletedEvent conversationDeletedEvent) {
        if (conversationDeletedEvent.getDocumentIds().isEmpty()) {
            return;
        }
        this.stringRedisTemplate.opsForStream()
            .add(RedisStream.DOCUMENT_CLEANUP, Map.of(
                RedisStream.FIELD_DOCUMENT_IDS, StreamFieldCodec.joinIds(conversationDeletedEvent.getDocumentIds()),
                RedisStream.FIELD_DOCUMENT_PATHS, StreamFieldCodec.joinPaths(conversationDeletedEvent.getDocumentPaths())
            ));
    }
}
