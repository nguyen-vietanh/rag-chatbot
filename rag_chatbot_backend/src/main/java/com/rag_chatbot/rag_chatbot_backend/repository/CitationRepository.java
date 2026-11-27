package com.rag_chatbot.rag_chatbot_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rag_chatbot.rag_chatbot_backend.entity.Citation;

public interface CitationRepository extends JpaRepository<Citation, Long> {

    List<Citation> findAllByMessage_IdIn(List<Long> messageIds);

    void deleteAllByMessage_IdIn(List<Long> messageIds);
}
