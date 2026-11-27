package com.rag_chatbot.rag_chatbot_backend.service.document;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class LocalStorageService {

    private static final Path DOCUMENT_STORAGE_DIR = Path.of("storage/documents");

    public List<Path> saveDocuments(List<MultipartFile> documents, Long userId, Long conversationId) {
        List<Path> savedDocumentPaths = new ArrayList<>();
        try {
            for (MultipartFile document : documents) {
                Path savedDocumentPath = this.saveDocument(document, userId, conversationId);
                savedDocumentPaths.add(savedDocumentPath);
            }
            return savedDocumentPaths;
        } catch (UncheckedIOException uncheckedIOException) {
            this.deleteDocuments(savedDocumentPaths);
            throw new RuntimeException("exception occurs while saving documents", uncheckedIOException);
        }
    }

    public Path resolveDocumentPath(Long userId, Long conversationId, String uniqueFilename) {
        return DOCUMENT_STORAGE_DIR.resolve(String.valueOf(userId)).resolve(String.valueOf(conversationId)).resolve(uniqueFilename);
    }

    private Path saveDocument(MultipartFile document, Long userId, Long conversationId) {
        String uniqueFilename = UUID.randomUUID().toString() + "." + StringUtils.getFilenameExtension(document.getOriginalFilename());
        Path destination = this.resolveDocumentPath(userId, conversationId, uniqueFilename);
        try {
            Files.createDirectories(destination.getParent());
        } catch (IOException ioException) {
            throw new UncheckedIOException("exception occurs while creating document storage directory", ioException);
        }

        try (InputStream inputStream = document.getInputStream()) {
            Files.copy(inputStream, destination);
        } catch (IOException ioException) {
            throw new UncheckedIOException("exception occurs while saving document to " + destination.toAbsolutePath(), ioException);
        }

        return destination;
    }

    public void deleteDocuments(List<Path> paths) {
        for(Path path : paths) {
            this.deleteDocument(path);
        }
    }

    private boolean deleteDocument(Path path) {
        try {
            return Files.deleteIfExists(path);
        } catch (IOException ioException) {
            log.warn("exception occurs while deleting document at " + path.toAbsolutePath(), ioException);
            return false;
        }
    }

    public String getGeneratedUniqueFilename(Path destination) {
        return destination.getFileName().toString();
    }
}
