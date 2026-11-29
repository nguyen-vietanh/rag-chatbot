package com.rag_chatbot.rag_chatbot_backend.event;

import java.util.Map;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.rag_chatbot.rag_chatbot_backend.constant.RedisStream;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RegisterEventListener {

    StringRedisTemplate stringRedisTemplate;
    
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleRegisterEvent(RegisterEvent registerEvent) {
        this.stringRedisTemplate.opsForStream()
            .add(RedisStream.VERIFICATION_EMAIL, Map.of(
                RedisStream.FIELD_EMAIL, registerEvent.getEmail(),
                RedisStream.FIELD_TOKEN_RAW, registerEvent.getTokenRaw()
            ));
    }
}
