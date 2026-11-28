package com.rag_chatbot.rag_chatbot_backend.service.conversation;

import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.rag_chatbot.rag_chatbot_backend.constant.ChatStreamEvent;
import com.rag_chatbot.rag_chatbot_backend.constant.DocumentStatus;
import com.rag_chatbot.rag_chatbot_backend.constant.MessageType;
import com.rag_chatbot.rag_chatbot_backend.constant.VectorStoreMetadata;
import com.rag_chatbot.rag_chatbot_backend.dto.FieldErrorDetail;
import com.rag_chatbot.rag_chatbot_backend.dto.request.ChatRequest;
import com.rag_chatbot.rag_chatbot_backend.dto.request.ConversationRequest;
import com.rag_chatbot.rag_chatbot_backend.dto.response.ChatResponse;
import com.rag_chatbot.rag_chatbot_backend.dto.response.ChatTokenResponse;
import com.rag_chatbot.rag_chatbot_backend.dto.response.ConversationListResponse;
import com.rag_chatbot.rag_chatbot_backend.dto.response.ConversationResponse;
import com.rag_chatbot.rag_chatbot_backend.dto.response.ErrorResponse;
import com.rag_chatbot.rag_chatbot_backend.dto.response.MessageResponse;
import com.rag_chatbot.rag_chatbot_backend.dto.response.MessageResponse.CitationResponse;
import com.rag_chatbot.rag_chatbot_backend.entity.Citation;
import com.rag_chatbot.rag_chatbot_backend.entity.Conversation;
import com.rag_chatbot.rag_chatbot_backend.entity.DocumentMetadata;
import com.rag_chatbot.rag_chatbot_backend.entity.Message;
import com.rag_chatbot.rag_chatbot_backend.entity.User;
import com.rag_chatbot.rag_chatbot_backend.event.ConversationDeletedEvent;
import com.rag_chatbot.rag_chatbot_backend.exception.AppException;
import com.rag_chatbot.rag_chatbot_backend.exception.ErrorCode;
import com.rag_chatbot.rag_chatbot_backend.repository.CitationRepository;
import com.rag_chatbot.rag_chatbot_backend.repository.ConversationRepository;
import com.rag_chatbot.rag_chatbot_backend.repository.DocumentMetadataRepository;
import com.rag_chatbot.rag_chatbot_backend.repository.MessageRepository;
import com.rag_chatbot.rag_chatbot_backend.service.document.DocumentVectorFilterUtils;
import com.rag_chatbot.rag_chatbot_backend.service.document.LocalStorageService;
import com.rag_chatbot.rag_chatbot_backend.service.user.UserService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConversationService {

    Clock clock;
    ConversationRepository conversationRepository;
    UserService userService;
    ChatClient chatClient;
    MessageRepository messageRepository;
    CitationRepository citationRepository;
    DocumentMetadataRepository documentMetadataRepository;
    LocalStorageService localStorageService;
    ApplicationEventPublisher applicationEventPublisher;
    TransactionTemplate transactionTemplate;

    public ConversationResponse createConversation() {
        User user = this.userService.findById(this.userService.getJwtAuthenticatedUserId());

        Conversation conversation = new Conversation();
        conversation.setCreatedAt(this.clock.instant());
        conversation.setUser(user);
        conversation = this.conversationRepository.save(conversation);

        return ConversationResponse.builder()
            .id(conversation.getId())
            .title(conversation.getTitle())
            .build();
    }

    public ConversationResponse getConversation(Long conversationId) {
        Conversation conversation = this.findOwnedConversation(conversationId);

        List<Message> messagesFoundByConversationId = this.messageRepository.findAllByConversation_IdOrderByCreatedAtAsc(conversationId);
        Map<Long, List<CitationResponse>> citationResponsesByMessageId = this.findCitationResponsesByMessageId(messagesFoundByConversationId);
        List<MessageResponse> getConversationResponseMessages = messagesFoundByConversationId.stream()
            .map(messageFoundByConversationId -> this.toMessageResponse(
                messageFoundByConversationId,
                citationResponsesByMessageId.getOrDefault(messageFoundByConversationId.getId(), List.of())))
            .toList();

        return ConversationResponse.builder()
            .id(conversation.getId())
            .title(conversation.getTitle())
            .messages(getConversationResponseMessages)
            .build();
    }

    public ConversationListResponse getConversationList() {
        List<ConversationResponse> conversations = this.conversationRepository
            .findAllByUser_IdOrderByCreatedAtDesc(this.userService.getJwtAuthenticatedUserId())
            .stream()
            .map(conversation -> ConversationResponse.builder()
                .id(conversation.getId())
                .title(conversation.getTitle())
                .build())
            .toList();
        ConversationListResponse conversationListResponse = new ConversationListResponse();
        conversationListResponse.setConversations(conversations);
        return conversationListResponse;
    }

    @Transactional
    public ConversationResponse updateConversationTitle(Long conversationId, ConversationRequest updateConversationTitleRequest) {
        Conversation conversation = this.findOwnedConversation(conversationId);
        conversation.setTitle(updateConversationTitleRequest.getTitle());
        conversation.setUpdatedAt(this.clock.instant());
        conversation = this.conversationRepository.save(conversation);

        return ConversationResponse.builder()
            .id(conversation.getId())
            .title(conversation.getTitle())
            .updatedAt(conversation.getUpdatedAt())
            .build();
    }

    @Transactional
    public void deleteConversation(Long conversationId) {
        this.findOwnedConversation(conversationId);
        List<DocumentMetadata> documents = this.documentMetadataRepository.findAllByConversation_IdOrderByCreatedAtAsc(conversationId);
        this.conversationRepository.deleteAllCitationByConversationId(conversationId);
        this.conversationRepository.deleteAllMessageByConversationId(conversationId);
        this.documentMetadataRepository.deleteAll(documents);
        this.conversationRepository.deleteById(conversationId);
        this.applicationEventPublisher.publishEvent(this.createConversationDeletedEvent(conversationId, documents));
    }

    @Transactional
    public void deleteChatHistory(Long conversationId) {
        this.findOwnedConversation(conversationId);
        this.conversationRepository.deleteAllCitationByConversationId(conversationId);
        this.conversationRepository.deleteAllMessageByConversationId(conversationId);
    }

    private ConversationDeletedEvent createConversationDeletedEvent(Long conversationId, List<DocumentMetadata> documents) {
        List<Long> documentIds = documents.stream().map(documentMetadata -> documentMetadata.getId()).toList();
        Long userId = this.userService.getJwtAuthenticatedUserId();
        List<Path> documentPaths = documents.stream()
            .map(document -> this.localStorageService.resolveDocumentPath(userId, conversationId, document.getUniqueName()))
            .toList();
        return new ConversationDeletedEvent(documentIds, documentPaths);
    }

    public ChatResponse chat(Long conversationId, ChatRequest chatRequest) {
        Conversation conversation = this.findOwnedConversation(conversationId);
        this.checkDocumentsSelectable(conversationId, chatRequest.getDocumentIds());

        ChatClientResponse chatClientResponse = this.chatClient.prompt()
            .messages(this.loadChatHistory(conversationId))
            .user(chatRequest.getPrompt())
            .advisors(advisorSpec -> advisorSpec
                .param(VectorStoreDocumentRetriever.FILTER_EXPRESSION, DocumentVectorFilterUtils.createDocumentIdFilter(chatRequest.getDocumentIds())))
            .call()
            .chatClientResponse();

        String answer = chatClientResponse.chatResponse().getResult().getOutput().getText();
        return this.transactionTemplate.execute(transactionStatus -> {
            Message userMessage = this.saveMessage(conversation, chatRequest.getPrompt(), MessageType.USER);
            Message assistantMessage = this.saveMessage(conversation, answer, MessageType.ASSISTANT);
            List<CitationResponse> citationResponses = this.saveCitations(chatClientResponse, assistantMessage).stream()
                .map(this::toCitationResponse)
                .toList();

            ChatResponse chatResponse = new ChatResponse();
            chatResponse.setUserMessage(this.toMessageResponse(userMessage, List.of()));
            chatResponse.setAssistantMessage(this.toMessageResponse(assistantMessage, citationResponses));
            return chatResponse;
        });
    }

    private MessageResponse toMessageResponse(Message message, List<CitationResponse> citationResponses) {
        return MessageResponse.builder()
            .id(message.getId())
            .content(message.getContent())
            .type(message.getType())
            .createdAt(message.getCreatedAt())
            .citations(citationResponses)
            .build();
    }

    public Conversation findOwnedConversation(Long conversationId) {
        Long userId = this.userService.getJwtAuthenticatedUserId();
        return this.conversationRepository.findByIdAndUser_Id(conversationId, userId)
            .orElseThrow(() -> AppException.notFound(ErrorCode.CONVERSATION_NOT_FOUND, "conversation not found"));
    }

    private void checkDocumentsSelectable(Long conversationId, Set<Long> documentIds) {
        long selectableDocumentCount = this.documentMetadataRepository
            .countByConversation_IdAndIdInAndStatus(conversationId, documentIds, DocumentStatus.READY);
        if (selectableDocumentCount != documentIds.size()) {
            throw AppException.fieldError(FieldErrorDetail.builder()
                .field("documentIds")
                .code(ErrorCode.INVALID_DOCUMENT_SELECTION)
                .message("selected documents must be ready and belong to the conversation")
                .rejectedValue(documentIds.toString())
                .build());
        }
    }

    private Message saveMessage(Conversation conversation, String content, MessageType type) {
        Message message = new Message();
        message.setContent(content);
        message.setType(type);
        message.setCreatedAt(this.clock.instant());
        message.setConversation(conversation);
        return this.messageRepository.save(message);
    }

    private Map<Long, List<CitationResponse>> findCitationResponsesByMessageId(List<Message> messages) {
        List<Long> messageIds = messages.stream().map(message -> message.getId()).toList();
        return this.citationRepository.findAllByMessage_IdIn(messageIds).stream()
            .collect(Collectors.groupingBy(
                citation -> citation.getMessage().getId(),
                Collectors.mapping(this::toCitationResponse, Collectors.toList())));
    }

    private CitationResponse toCitationResponse(Citation citation) {
        return CitationResponse.builder()
            .id(citation.getId())
            .document(citation.getDocument())
            .content(citation.getContent())
            .page(citation.getPage())
            .build();
    }

    private List<Citation> saveCitations(ChatClientResponse chatClientResponse, Message assistantResponse) {
        @SuppressWarnings("unchecked")
        List<Document> retrievedDocuments = (List<Document>)chatClientResponse.context()
            .getOrDefault(RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT, List.of());

        List<Citation> citations = retrievedDocuments.stream()
            .map(retrievedDocument -> {
                Citation citation = new Citation();
                citation.setDocument((String)retrievedDocument.getMetadata().get(VectorStoreMetadata.ORIGINAL_DOCUMENT_NAME));
                citation.setContent(retrievedDocument.getText());
                citation.setCreatedAt(this.clock.instant());
                citation.setMessage(assistantResponse);
                return citation;
            })
            .toList();

        return this.citationRepository.saveAll(citations);
    } 

    private List<org.springframework.ai.chat.messages.Message> loadChatHistory(Long conversationId) {
        List<Message> recentMessages = new ArrayList<>(this.messageRepository.findTop20ByConversation_IdOrderByCreatedAtDescIdDesc(conversationId));
        Collections.reverse(recentMessages);
        return recentMessages.stream()
            .map(message -> message.getType() == MessageType.USER
                ? (org.springframework.ai.chat.messages.Message) new UserMessage(message.getContent())
                : new AssistantMessage(message.getContent()))
            .toList();
    }

    public Flux<ServerSentEvent<Object>> streamChat(Long conversationId, ChatRequest chatRequest) {
        Conversation conversation = this.findOwnedConversation(conversationId);
        this.checkDocumentsSelectable(conversationId, chatRequest.getDocumentIds());

        Flux<ChatClientResponse> chunks = this.chatClient.prompt()
            .messages(this.loadChatHistory(conversationId))
            .user(chatRequest.getPrompt())
            .advisors(advisorSpec -> advisorSpec
                .param(VectorStoreDocumentRetriever.FILTER_EXPRESSION, DocumentVectorFilterUtils.createDocumentIdFilter(chatRequest.getDocumentIds())))
            .stream()
            .chatClientResponse();

        StringBuilder answer = new StringBuilder();
        AtomicReference<ChatClientResponse> lastChunk = new AtomicReference<>();

        Flux<ServerSentEvent<Object>> tokenEvents = chunks
            .doOnNext(lastChunk::set)
            .map(ConversationService::extractToken)
            .filter(token -> !token.isEmpty())
            .doOnNext(answer::append)
            .map(token -> toEvent(ChatStreamEvent.TOKEN, new ChatTokenResponse(token)));

        Mono<ServerSentEvent<Object>> doneEvent = Mono
            .fromCallable(() -> this.transactionTemplate.execute(transactionStatus -> {
                Message userMessage = this.saveMessage(conversation, chatRequest.getPrompt(), MessageType.USER);
                Message assistantMessage = this.saveMessage(conversation, answer.toString(), MessageType.ASSISTANT);
                List<CitationResponse> citationResponses = this.saveCitations(lastChunk.get(), assistantMessage)
                    .stream()
                    .map(this::toCitationResponse)
                    .toList();
                ChatResponse chatResponse = new ChatResponse();
                chatResponse.setUserMessage(this.toMessageResponse(userMessage, List.of()));
                chatResponse.setAssistantMessage(this.toMessageResponse(assistantMessage, citationResponses));
                return chatResponse;
            }))
            .subscribeOn(Schedulers.boundedElastic())
            .map(chatResponse -> toEvent(ChatStreamEvent.DONE, chatResponse));

        return tokenEvents
            .concatWith(doneEvent) // subscribe doneEvent(Mono) after tokenEvents onComplete
            .onErrorResume(error -> Mono.just(this.toErrorEvent(error))); // Spring subscribe Flux pipeline here
    }

    private static String extractToken(ChatClientResponse chunk) {
        org.springframework.ai.chat.model.ChatResponse chatResponse = chunk.chatResponse();
        if (chatResponse == null || chatResponse.getResult() == null) {
            return "";
        }
        String text = chatResponse.getResult().getOutput().getText();
        return text == null ? "" : text;
    }

    private static ServerSentEvent<Object> toEvent(String eventName, Object payload) {
        return ServerSentEvent.<Object>builder(payload)
            .event(eventName)
            .build();
    }

    private ServerSentEvent<Object> toErrorEvent(Throwable error) {
        log.error("chat stream failed", error);
        ErrorResponse<Object> body = ErrorResponse.<Object>builder()
            .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
            .message("chat stream failed")
            .code(ErrorCode.CHAT_STREAM_FAILED)
            .timestamp(this.clock.instant())
            .build();
        return toEvent(ChatStreamEvent.ERROR, body);
    }
}
