package com.rag_chatbot.rag_chatbot_backend.stream;

import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.stereotype.Component;

import com.rag_chatbot.rag_chatbot_backend.constant.RedisStream;
import com.rag_chatbot.rag_chatbot_backend.service.document.DocumentIngestionService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DocumentIngestionStreamListener implements StreamListener<String, MapRecord<String, String, String>> {

    DocumentIngestionService documentIngestionService;
    StringRedisTemplate stringRedisTemplate;

    @Override
    public void onMessage(MapRecord<String, String, String> streamRecord) {
        String documentPaths = streamRecord.getValue().get(RedisStream.FIELD_DOCUMENT_PATHS);
        this.documentIngestionService.processDocuments(StreamFieldCodec.splitPaths(documentPaths));
        this.stringRedisTemplate.opsForStream().acknowledge(RedisStream.CONSUMER_GROUP, streamRecord);
    }

}
