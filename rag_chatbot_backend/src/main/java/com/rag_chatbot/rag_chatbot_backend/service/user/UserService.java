package com.rag_chatbot.rag_chatbot_backend.service.user;


import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import com.rag_chatbot.rag_chatbot_backend.entity.User;
import com.rag_chatbot.rag_chatbot_backend.repository.UserRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserService {

    UserRepository userRepository;
    
    public Long getJwtAuthenticatedUserId() {
        Jwt jwt = (Jwt)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return jwt.getClaim("id");
    }

    public User findById(Long userId) {
        return this.userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("user with id " + userId + " not found in the database"));
    }
}
