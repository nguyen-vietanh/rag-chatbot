package com.rag_chatbot.rag_chatbot_backend.dto;

import org.springframework.web.multipart.MultipartFile;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InspectedDocument {
    MultipartFile document;
    String checksum;
    String mime;
}
