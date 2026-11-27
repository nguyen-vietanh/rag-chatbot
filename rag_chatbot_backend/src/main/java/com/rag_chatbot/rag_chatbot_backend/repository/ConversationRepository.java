package com.rag_chatbot.rag_chatbot_backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.rag_chatbot.rag_chatbot_backend.entity.Conversation;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    
    Optional<Conversation> findByIdAndUser_Id(Long conversationId, Long userId);

    @Modifying
    @Query("delete from Message m where m.conversation.id = :conversationId")
    void deleteAllMessageByConversationId(Long conversationId);

    @Modifying
    @Query("delete from Citation c where c.message.conversation.id = :conversationId")
    void deleteAllCitationByConversationId(Long conversationId);

    List<Conversation> findAllByUser_IdOrderByCreatedAtDesc(Long userId);
}
