package com.rag_chatbot.rag_chatbot_backend.stream;

import java.util.Map;

import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.stereotype.Component;

import com.rag_chatbot.rag_chatbot_backend.constant.RedisStream;
import com.rag_chatbot.rag_chatbot_backend.service.document.DocumentIngestionService;
import com.rag_chatbot.rag_chatbot_backend.service.document.LocalStorageService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DocumentCleanupStreamListener implements StreamListener<String, MapRecord<String, String, String>> {

    DocumentIngestionService documentIngestionService;
    LocalStorageService localStorageService;
    StringRedisTemplate stringRedisTemplate;

    @Override
    public void onMessage(MapRecord<String, String, String> streamRecord) {
        Map<String, String> fields = streamRecord.getValue();
        this.localStorageService.deleteDocuments(StreamFieldCodec.splitPaths(fields.get(RedisStream.FIELD_DOCUMENT_PATHS)));
        this.documentIngestionService.removeDocumentChunks(StreamFieldCodec.splitIds(fields.get(RedisStream.FIELD_DOCUMENT_IDS)));
        this.stringRedisTemplate.opsForStream().acknowledge(RedisStream.CONSUMER_GROUP, streamRecord);
    }
    
}
