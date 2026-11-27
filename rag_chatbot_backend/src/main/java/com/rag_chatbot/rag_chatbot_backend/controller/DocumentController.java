package com.rag_chatbot.rag_chatbot_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.rag_chatbot.rag_chatbot_backend.dto.response.DocumentListResponse;
import com.rag_chatbot.rag_chatbot_backend.dto.response.DocumentResponse;
import com.rag_chatbot.rag_chatbot_backend.dto.response.SuccessResponse;
import com.rag_chatbot.rag_chatbot_backend.service.document.DocumentService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RestController
@RequestMapping("/api/conversations/{conversationId}/documents")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DocumentController {

    DocumentService documentService;
    
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse<List<DocumentResponse>>> upload(
        @PathVariable(name = "conversationId") Long conversationId,
        @RequestPart(name = "documents") List<MultipartFile> documents
    ) {
        List<DocumentResponse> uploadResponses = this.documentService.upload(conversationId, documents);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(SuccessResponse.<List<DocumentResponse>>builder()
                .status(HttpStatus.CREATED.value())
                .message("upload documents success")
                .data(uploadResponses)
                .build());
    }

    @DeleteMapping(path = "/{documentId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse<Void>> deleteDocument(
        @PathVariable(name = "conversationId") Long conversationId,
        @PathVariable(name = "documentId") Long documentId
    ) {
        this.documentService.deleteDocument(conversationId, documentId);
        return ResponseEntity.ok()
            .body(SuccessResponse.<Void>builder()
                .status(HttpStatus.OK.value())
                .message("delete document success")
                .build());
    }

    @DeleteMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse<Void>> deleteAllDocuments(@PathVariable(name = "conversationId") Long conversationId) {
        this.documentService.deleteAllDocuments(conversationId);
        return ResponseEntity.ok()
            .body(SuccessResponse.<Void>builder()
                .status(HttpStatus.OK.value())
                .message("delete all documents success")
                .build());
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse<DocumentListResponse>> getDocuments(@PathVariable(name = "conversationId") Long conversationId) {
        return ResponseEntity.ok()
            .body(SuccessResponse.<DocumentListResponse>builder()
                .status(HttpStatus.OK.value())
                .message("get documents success")
                .data(this.documentService.getDocuments(conversationId))
                .build());
    }
}
