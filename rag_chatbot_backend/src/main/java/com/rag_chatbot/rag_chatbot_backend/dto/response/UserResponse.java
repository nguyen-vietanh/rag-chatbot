package com.rag_chatbot.rag_chatbot_backend.dto.response;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.rag_chatbot.rag_chatbot_backend.entity.User;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserResponse {
    Long id;
    String email;
    Boolean emailVerified;
    Set<String> authorities;

    public static UserResponse fromUser(User user) {
        return UserResponse.builder()
            .id(user.getId())
            .email(user.getEmail())
            .emailVerified(user.getEmailVerified())
            .build();
    }
}
