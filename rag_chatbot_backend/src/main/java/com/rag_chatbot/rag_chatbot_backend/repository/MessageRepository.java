package com.rag_chatbot.rag_chatbot_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rag_chatbot.rag_chatbot_backend.entity.Message;

public interface MessageRepository extends JpaRepository<Message, Long> {
    
    List<Message> findAllByConversation_IdOrderByCreatedAtAsc(Long conversationId);

    List<Message> findTop20ByConversation_IdOrderByCreatedAtDescIdDesc(Long conversationId);
}
