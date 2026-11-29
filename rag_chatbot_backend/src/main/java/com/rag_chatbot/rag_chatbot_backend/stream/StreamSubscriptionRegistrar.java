package com.rag_chatbot.rag_chatbot_backend.stream;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;
import org.springframework.data.redis.stream.StreamMessageListenerContainer.StreamReadRequest;
import org.springframework.stereotype.Component;

import com.rag_chatbot.rag_chatbot_backend.constant.RedisStream;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StreamSubscriptionRegistrar {
    
    StreamMessageListenerContainer<String, MapRecord<String, String, String>> streamMessageListenerContainer;
    StringRedisTemplate stringRedisTemplate;
    VerificationEmailStreamListener verificationEmailStreamListener;
    DocumentIngestionStreamListener documentIngestionStreamListener;
    DocumentCleanupStreamListener documentCleanupStreamListener;

    @EventListener(ApplicationReadyEvent.class)
    public void registerSubscriptions() {
        this.subscribe(RedisStream.VERIFICATION_EMAIL, this.verificationEmailStreamListener);
        this.subscribe(RedisStream.DOCUMENT_INGESTION, this.documentIngestionStreamListener);
        this.subscribe(RedisStream.DOCUMENT_CLEANUP, this.documentCleanupStreamListener);
    }

    private void subscribe(String stream, StreamListener<String, MapRecord<String, String, String>> streamListener) {
        this.createGroupIfAbsent(stream);
        StreamReadRequest<String> streamReadRequest = StreamReadRequest
            .builder(StreamOffset.create(stream, ReadOffset.lastConsumed()))
            .consumer(Consumer.from(RedisStream.CONSUMER_GROUP, RedisStream.CONSUMER_NAME))
            .autoAcknowledge(false)
            .cancelOnError(error -> false)
            .build();
        this.streamMessageListenerContainer.register(streamReadRequest, streamListener);
    }

    private void createGroupIfAbsent(String stream) {
        try {
            this.stringRedisTemplate.opsForStream().createGroup(stream, ReadOffset.from("0"), RedisStream.CONSUMER_GROUP);
        } catch (DataAccessException dataAccessException) {
            if (!String.valueOf(dataAccessException.getMostSpecificCause().getMessage()).contains("BUSYGROUP")) {
                throw dataAccessException;
            }
        }
    }
}
