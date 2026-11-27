package com.rag_chatbot.rag_chatbot_backend.entity;

import java.time.Instant;

import com.rag_chatbot.rag_chatbot_backend.constant.DocumentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@Entity
@Table(
    name = "document_metadata",
    uniqueConstraints = @UniqueConstraint(columnNames = { "conversation_id", "checksum" })
)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DocumentMetadata {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, unique = true)
    String uniqueName;

    @Column(nullable = false)
    String name;

    @Column(nullable = false)
    String extension;

    @Column(nullable = false)
    String mime;

    @Column(nullable = false)
    Long size;

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false)
    DocumentStatus status;

    String error;

    @Column(nullable = false)
    String checksum;

    @Column(nullable = false, updatable = false)
    Instant createdAt;

    Instant updatedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conversation_id", nullable = false)
    Conversation conversation;
}
