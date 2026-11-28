package com.rag_chatbot.rag_chatbot_backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rag_chatbot.rag_chatbot_backend.dto.request.ChatRequest;
import com.rag_chatbot.rag_chatbot_backend.dto.request.ConversationRequest;
import com.rag_chatbot.rag_chatbot_backend.dto.response.ChatResponse;
import com.rag_chatbot.rag_chatbot_backend.dto.response.ConversationListResponse;
import com.rag_chatbot.rag_chatbot_backend.dto.response.ConversationResponse;
import com.rag_chatbot.rag_chatbot_backend.dto.response.SuccessResponse;
import com.rag_chatbot.rag_chatbot_backend.service.conversation.ConversationService;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConversationController {

    ConversationService conversationService;
    
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse<ConversationResponse>> createConversation() {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(SuccessResponse.<ConversationResponse>builder()
                .status(HttpStatus.CREATED.value())
                .message("create conversation success")
                .data(this.conversationService.createConversation())
                .build());
    }

    @GetMapping(path = "/{conversationId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse<ConversationResponse>> getConversation(@PathVariable(name = "conversationId") Long conversationId) {
        return ResponseEntity.status(HttpStatus.OK)
            .body(SuccessResponse.<ConversationResponse>builder()
                .status(HttpStatus.OK.value())
                .message("get conversation success")
                .data(this.conversationService.getConversation(conversationId))
                .build());
    }

    @PatchMapping(path = "/{conversationId}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse<ConversationResponse>> updateConversationTitle(
        @PathVariable(name = "conversationId") Long conversationId, 
        @Valid @RequestBody ConversationRequest updateConversationTitleRequest
    ) {
        return ResponseEntity.status(HttpStatus.OK)
            .body(SuccessResponse.<ConversationResponse>builder()
                .status(HttpStatus.OK.value())
                .message("update conversation title success")
                .data(this.conversationService.updateConversationTitle(conversationId, updateConversationTitleRequest))
                .build());
    }

    @DeleteMapping(path = "/{conversationId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse<Void>> deleteConversation(@PathVariable(name = "conversationId") Long conversationId) {
        this.conversationService.deleteConversation(conversationId);
        return ResponseEntity.status(HttpStatus.OK)
            .body(SuccessResponse.<Void>builder()
                .status(HttpStatus.OK.value())
                .message("delete conversation success")
                .build());
    }

    @PostMapping(path = "/{conversationId}/messages", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse<ChatResponse>> chat(@PathVariable(name = "conversationId") Long conversationId, @Valid @RequestBody ChatRequest chatRequest) {
        return ResponseEntity.status(HttpStatus.OK)
            .body(SuccessResponse.<ChatResponse>builder()
                .status(HttpStatus.OK.value())
                .data(this.conversationService.chat(conversationId, chatRequest))
                .build());
    }

    @PostMapping(path = "/{conversationId}/messages/stream",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseEntity<Flux<ServerSentEvent<Object>>> streamChat(
        @PathVariable(name = "conversationId") Long conversationId,
        @Valid @RequestBody ChatRequest chatRequest
    ) {
        return ResponseEntity.ok()
            .header("X-Accel-Buffering", "no")
            .body(this.conversationService.streamChat(conversationId, chatRequest));
    }

    @DeleteMapping(path = "/{conversationId}/messages", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse<Void>> deleteChatHistory(@PathVariable(name = "conversationId") Long conversationId) {
        this.conversationService.deleteChatHistory(conversationId);
        return ResponseEntity.status(HttpStatus.OK)
            .body(SuccessResponse.<Void>builder()
                .status(HttpStatus.OK.value())
                .message("delete chat history success")
                .build());
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse<ConversationListResponse>> getConversationList() {
        return ResponseEntity.status(HttpStatus.OK)
            .body(SuccessResponse.<ConversationListResponse>builder()
                .status(HttpStatus.OK.value())
                .message("get conversation list success")
                .data(this.conversationService.getConversationList())
                .build());
    }
}
