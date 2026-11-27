package com.rag_chatbot.rag_chatbot_backend.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import com.rag_chatbot.rag_chatbot_backend.constant.DocumentStatus;
import com.rag_chatbot.rag_chatbot_backend.entity.DocumentMetadata;

public interface DocumentMetadataRepository extends JpaRepository<DocumentMetadata, Long> {

    @Modifying
    @Transactional
    @Query("update DocumentMetadata d set d.status = :status where d.uniqueName = :uniqueName")
    int updateStatusByUniqueName(String uniqueName, DocumentStatus status);

    List<DocumentMetadata> findAllByConversation_IdAndChecksumIn(Long conversationId, List<String> checksumList);

    Optional<DocumentMetadata> findByUniqueName(String uniqueName);

    Optional<DocumentMetadata> findByIdAndConversation_Id(Long documentId, Long conversationId);

    List<DocumentMetadata> findAllByConversation_IdOrderByCreatedAtAsc(Long conversationId);

    long countByConversation_IdAndIdInAndStatus(Long conversationId, Collection<Long> documentIds, DocumentStatus status);
}
