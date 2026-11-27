package com.rag_chatbot.rag_chatbot_backend.event;

import java.nio.file.Path;
import java.util.List;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConversationDeletedEvent {
    List<Long> documentIds;
    List<Path> documentPaths;
}
