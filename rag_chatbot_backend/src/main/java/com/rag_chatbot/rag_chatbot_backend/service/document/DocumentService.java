package com.rag_chatbot.rag_chatbot_backend.service.document;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

import org.apache.tika.Tika;
import org.apache.tika.io.TikaInputStream;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.rag_chatbot.rag_chatbot_backend.constant.DocumentStatus;
import com.rag_chatbot.rag_chatbot_backend.dto.InspectedDocument;
import com.rag_chatbot.rag_chatbot_backend.dto.response.DocumentListResponse;
import com.rag_chatbot.rag_chatbot_backend.dto.response.DocumentResponse;
import com.rag_chatbot.rag_chatbot_backend.entity.Conversation;
import com.rag_chatbot.rag_chatbot_backend.entity.DocumentMetadata;
import com.rag_chatbot.rag_chatbot_backend.event.DocumentsDeletedEvent;
import com.rag_chatbot.rag_chatbot_backend.event.UploadEvent;
import com.rag_chatbot.rag_chatbot_backend.exception.AppException;
import com.rag_chatbot.rag_chatbot_backend.exception.ErrorCode;
import com.rag_chatbot.rag_chatbot_backend.repository.DocumentMetadataRepository;
import com.rag_chatbot.rag_chatbot_backend.service.conversation.ConversationService;
import com.rag_chatbot.rag_chatbot_backend.service.user.UserService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DocumentService {

    private static final Tika TIKA = new Tika();

    Clock clock;
    ApplicationEventPublisher applicationEventPublisher;
    LocalStorageService localStorageService;
    DocumentMetadataRepository documentMetadataRepository;
    ConversationService conversationService;
    UserService userService;
    TransactionTemplate transactionTemplate;

    public List<DocumentResponse> upload(Long conversationId, List<MultipartFile> documents) {
        Conversation conversation = this.conversationService.findOwnedConversation(conversationId);
        DocumentValidationUtils.validateDocuments(documents);
        List<InspectedDocument> inspectedDocuments = this.inspectDocuments(documents);
        DocumentValidationUtils.validateInspectedDocuments(inspectedDocuments);
        this.checkDuplicateUpload(inspectedDocuments, conversationId);
        Long userId = this.userService.getJwtAuthenticatedUserId();
        List<Path> savedDocumentPaths = this.localStorageService.saveDocuments(documents, userId, conversationId);
        List<DocumentMetadata> savedDocumentMetadataList = this.transactionTemplate.execute(transactionStatus -> {
            this.applicationEventPublisher.publishEvent(new UploadEvent(savedDocumentPaths));
            return this.saveDocumentMetadata(inspectedDocuments, savedDocumentPaths, conversation);
        });
        List<DocumentResponse> uploadResponses = savedDocumentMetadataList.stream()
            .map(documentMetadata -> DocumentResponse.fromDocumentMetadata(documentMetadata))
            .toList();
        return uploadResponses;
    }

    private List<InspectedDocument> inspectDocuments(List<MultipartFile> documents) {
        return documents.stream()
            .map(document -> InspectedDocument.builder()
                .document(document)
                .checksum(DocumentChecksumUtils.createDocumentChecksum(document))
                .mime(this.detectDocumentMimeType(document))
                .build())
            .toList();
    }

    private List<DocumentMetadata> saveDocumentMetadata(List<InspectedDocument> inspectedDocuments, List<Path> savedDocumentPaths, Conversation conversation) {
        List<DocumentMetadata> documentMetadataList = this.createDocumentMetadataList(inspectedDocuments, savedDocumentPaths, conversation);
        return this.documentMetadataRepository.saveAllAndFlush(documentMetadataList);
    }

    private List<DocumentMetadata> createDocumentMetadataList(List<InspectedDocument> inspectedDocuments, List<Path> savedDocumentPaths, Conversation conversation) {
        List<DocumentMetadata> documentMetadataList = new ArrayList<>();
        for(int i = 0; i < inspectedDocuments.size(); i++) {
            documentMetadataList.add(this.createDocumentMetadata(inspectedDocuments.get(i), savedDocumentPaths.get(i), conversation));
        }
        return documentMetadataList;
    }

    private DocumentMetadata createDocumentMetadata(InspectedDocument inspectedDocument, Path storageDestination, Conversation conversation) {
        MultipartFile document = inspectedDocument.getDocument();
        DocumentMetadata documentMetadata = new DocumentMetadata();
        documentMetadata.setUniqueName(this.localStorageService.getGeneratedUniqueFilename(storageDestination));
        documentMetadata.setName(document.getOriginalFilename());
        documentMetadata.setExtension(StringUtils.getFilenameExtension(document.getOriginalFilename()));
        documentMetadata.setMime(inspectedDocument.getMime());
        documentMetadata.setSize(document.getSize());
        documentMetadata.setChecksum(inspectedDocument.getChecksum());
        documentMetadata.setStatus(DocumentStatus.PROCESSING);
        documentMetadata.setCreatedAt(this.clock.instant());
        documentMetadata.setConversation(conversation);
        return documentMetadata;
    }

    private String detectDocumentMimeType(MultipartFile document) {
        try(InputStream inputStream = TikaInputStream.get(document.getInputStream())) {
            return TIKA.detect(inputStream);
        } catch(IOException ioException) {
            throw new UncheckedIOException("exception occurs while detecting MultipartFile mime type", ioException);
        }
    }

    private void checkDuplicateUpload(List<InspectedDocument> inspectedDocuments, Long conversationId) {
        List<String> checksumList = inspectedDocuments.stream()
            .map(inspectedDocument -> inspectedDocument.getChecksum())
            .toList();
        List<DocumentMetadata> foundByChecksumList = this.documentMetadataRepository.findAllByConversation_IdAndChecksumIn(conversationId, checksumList);
        if (!foundByChecksumList.isEmpty()) {
            List<DocumentResponse> duplicateDocuments = foundByChecksumList.stream()
                .map(documentMetadata -> DocumentResponse.builder()
                    .name(documentMetadata.getName())
                    .size(documentMetadata.getSize())
                    .status(documentMetadata.getStatus())
                    .createdAt(documentMetadata.getCreatedAt())
                    .checksum(documentMetadata.getChecksum())
                    .build())
                .toList();
            throw AppException.badRequest(ErrorCode.DUPLICATE_DOCUMENT_UPLOADED, "duplicate documents uploaded", duplicateDocuments);
        }
    }

    @Transactional
    public void deleteDocument(Long conversationId, Long documentId) {
        this.conversationService.findOwnedConversation(conversationId);
        DocumentMetadata document = this.documentMetadataRepository.findByIdAndConversation_Id(documentId, conversationId)
            .orElseThrow(() -> AppException.notFound(ErrorCode.DOCUMENT_NOT_FOUND, "document not found"));
        this.checkNoDocumentProcessing(List.of(document));
        this.documentMetadataRepository.delete(document);
        this.applicationEventPublisher.publishEvent(this.createDocumentsDeletedEvent(conversationId, List.of(document)));
    }

    @Transactional
    public void deleteAllDocuments(Long conversationId) {
        this.conversationService.findOwnedConversation(conversationId);
        List<DocumentMetadata> documents = this.documentMetadataRepository.findAllByConversation_IdOrderByCreatedAtAsc(conversationId);
        this.checkNoDocumentProcessing(documents);
        this.documentMetadataRepository.deleteAll(documents);
        this.applicationEventPublisher.publishEvent(this.createDocumentsDeletedEvent(conversationId, documents));
    }

    private void checkNoDocumentProcessing(List<DocumentMetadata> documents) {
        List<DocumentResponse> processingDocuments = documents.stream()
            .filter(document -> document.getStatus() == DocumentStatus.PROCESSING)
            .map(document -> DocumentResponse.fromDocumentMetadata(document))
            .toList();
        if (!processingDocuments.isEmpty()) {
            throw AppException.badRequest(ErrorCode.DOCUMENT_STILL_PROCESSING, "documents are still processing", processingDocuments);
        }
    }

    private DocumentsDeletedEvent createDocumentsDeletedEvent(Long conversationId, List<DocumentMetadata> documents) {
        Long userId = this.userService.getJwtAuthenticatedUserId();
        List<Long> documentIds = documents.stream().map(document -> document.getId()).toList();
        List<Path> documentPaths = documents.stream()
            .map(document -> this.localStorageService.resolveDocumentPath(userId, conversationId, document.getUniqueName()))
            .toList();
        return new DocumentsDeletedEvent(documentIds, documentPaths);
    }

    public DocumentListResponse getDocuments(Long conversationId) {
        this.conversationService.findOwnedConversation(conversationId);
        List<DocumentResponse> documents = this.documentMetadataRepository
            .findAllByConversation_IdOrderByCreatedAtAsc(conversationId)
            .stream()
            .map(documentMetadata -> DocumentResponse.fromDocumentMetadata(documentMetadata))
            .toList();

        return DocumentListResponse.builder()
            .documents(documents)
            .build();
    }
}
