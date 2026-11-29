package com.rag_chatbot.rag_chatbot_backend.stream;

import java.util.Map;

import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.stereotype.Component;

import com.rag_chatbot.rag_chatbot_backend.constant.RedisStream;
import com.rag_chatbot.rag_chatbot_backend.service.auth.EmailService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class VerificationEmailStreamListener implements StreamListener<String, MapRecord<String, String, String>> {

    EmailService emailService;
    StringRedisTemplate stringRedisTemplate;

    @Override
    public void onMessage(MapRecord<String, String, String> streamRecord) {
        Map<String, String> fields = streamRecord.getValue();
        this.emailService.sendVerificationEmail(fields.get(RedisStream.FIELD_EMAIL), fields.get(RedisStream.FIELD_TOKEN_RAW));
        this.stringRedisTemplate.opsForStream().acknowledge(RedisStream.CONSUMER_GROUP, streamRecord);
    }
    
}
