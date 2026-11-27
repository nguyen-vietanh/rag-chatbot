package com.rag_chatbot.rag_chatbot_backend.service.document;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.rag_chatbot.rag_chatbot_backend.dto.response.DocumentResponse;
import com.rag_chatbot.rag_chatbot_backend.exception.AppException;
import com.rag_chatbot.rag_chatbot_backend.exception.ErrorCode;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import com.rag_chatbot.rag_chatbot_backend.dto.InspectedDocument;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DocumentValidationUtils {

    private static final Long PER_UPLOAD_LIMIT = 10L;
    private static final Long _1_MB = 1024L * 1024;
    private static final Long FILE_SIZE_LIMIT = 20L * _1_MB;
    private static final Long TOTAL_SIZE_LIMIT = 200L * _1_MB;
    private static final Map<String, Set<String>> ALLOWLIST = Map.of(
        "application/pdf", Set.of("pdf"),
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document", Set.of("docx"),
        "text/markdown", Set.of("md"),
        "text/plain", Set.of("txt", "md"));

    public static void validateDocuments(List<MultipartFile> documents) {
        checkPerUploadLimit(documents);
        checkTotalUploadSizeLimit(documents);
        checkEmptyFile(documents);
        checkFileSizeLimit(documents);
        checkBlankFilename(documents);
        checkBlankFileExtension(documents);
    }

    public static void validateInspectedDocuments(List<InspectedDocument> inspectedDocuments) {
        checkUnsupportedMimeType(inspectedDocuments);
        checkInvalidFileExtension(inspectedDocuments);
        checkDuplicateDocuments(inspectedDocuments);
    }

    private static void checkPerUploadLimit(List<MultipartFile> documents) {
        if (documents.size() > PER_UPLOAD_LIMIT) {
            throw AppException.badRequest(ErrorCode.PER_UPLOAD_LIMIT_EXCEED,
                "submit up to " + PER_UPLOAD_LIMIT + " files per time. " + documents.size() + " file are being submitted.");
        }
    }

    private static void checkTotalUploadSizeLimit(List<MultipartFile> documents) {
        Long totalUploadSize = 0L;
        for(MultipartFile document : documents) {
            totalUploadSize += document.getSize();
        }

        if (totalUploadSize > TOTAL_SIZE_LIMIT) {
            throw AppException.badRequest(ErrorCode.TOTAL_SIZE_LIMIT_EXCEED,
                "total size of all submitted files must not be exceed " + TOTAL_SIZE_LIMIT / _1_MB
                    + " MB. current size is " + totalUploadSize / _1_MB + " MB.");
        }
    }

    private static void checkEmptyFile(List<MultipartFile> documents) {
        List<DocumentResponse> emptyFiles = new ArrayList<>();
        for(MultipartFile document : documents) {
            if (document.isEmpty()) {
                emptyFiles.add(DocumentResponse.builder()
                    .name(document.getOriginalFilename())
                    .size(document.getSize())
                    .build());
            }
        }
        
        if (!emptyFiles.isEmpty()) {
            throw AppException.badRequest(ErrorCode.EMPTY_FILE_SUBMITTED, "must not submit files having 0 byte", emptyFiles);
        }
    }

    private static void checkFileSizeLimit(List<MultipartFile> documents) {
        List<DocumentResponse> largeFiles = new ArrayList<>();
        for(MultipartFile document : documents) {
            if (document.getSize() > FILE_SIZE_LIMIT) {
                largeFiles.add(DocumentResponse.builder()
                    .name(document.getOriginalFilename())
                    .size(document.getSize() / _1_MB)
                    .build());
            }
        }

        if (!largeFiles.isEmpty()) {
            throw AppException.badRequest(ErrorCode.FILE_SIZE_LIMIT_EXCEED,
                "size of each submitted file must not be exceed " + FILE_SIZE_LIMIT / _1_MB + " MB", largeFiles);
        }
    }

    private static void checkBlankFilename(List<MultipartFile> documents) {
        int count = 0;
        for(MultipartFile document : documents) {
            String originalFilename = document.getOriginalFilename();
            if (originalFilename == null || originalFilename.isBlank()) {
                count++;
            }
        }

        if (count > 0) {
            throw AppException.badRequest(ErrorCode.BLANK_FILENAME,
                "there are " + count + " files having blank name submitted");
        }
    }

    private static void checkBlankFileExtension(List<MultipartFile> documents) {
        List<String> blankExtensionFiles = new ArrayList<>();
        for(MultipartFile document : documents) {
            String filenameExtension = StringUtils.getFilenameExtension(document.getOriginalFilename());
            if (filenameExtension == null || filenameExtension.isBlank()) {
                blankExtensionFiles.add(document.getOriginalFilename());
            }
        }

        if (!blankExtensionFiles.isEmpty()) {
            throw AppException.badRequest(ErrorCode.BLANK_FILE_EXTENSION,
                "must not submit files having blank extension", blankExtensionFiles);
        }
    }

    private static void checkUnsupportedMimeType(List<InspectedDocument> inspectedDocuments) {
        List<DocumentResponse> invalidMimeFiles = new ArrayList<>();
        for(InspectedDocument inspectedDocument : inspectedDocuments) {
            if (!ALLOWLIST.containsKey(inspectedDocument.getMime())) {
                invalidMimeFiles.add(DocumentResponse.builder()
                    .name(inspectedDocument.getDocument().getOriginalFilename())
                    .mime(inspectedDocument.getMime())
                    .build());
            }
        }

        if(!invalidMimeFiles.isEmpty()) {
            throw AppException.badRequest(ErrorCode.UNSUPPORTED_MIME_TYPE,
                "must not submit file having unsupported mime type",
                DocumentResponse.builder().supported(ALLOWLIST.keySet()).files(invalidMimeFiles).build());
        }
    }

    private static void checkInvalidFileExtension(List<InspectedDocument> inspectedDocuments) {
        List<DocumentResponse> invalidExtensionFiles = new ArrayList<>();
        for(InspectedDocument inspectedDocument : inspectedDocuments) {
            MultipartFile document = inspectedDocument.getDocument();
            String detectedMime = inspectedDocument.getMime();
            String filenameExtension = StringUtils.getFilenameExtension(document.getOriginalFilename());

            if (!ALLOWLIST.get(detectedMime).contains(filenameExtension.toLowerCase())) {
                invalidExtensionFiles.add(DocumentResponse.builder()
                    .name(document.getOriginalFilename())
                    .mime(detectedMime)
                    .extension(filenameExtension)
                    .required(ALLOWLIST.get(detectedMime))
                    .build());
            }
        }

        if (!invalidExtensionFiles.isEmpty()) {
            throw AppException.badRequest(ErrorCode.INVALID_FILE_EXTENSION,
                "must not submit file having extension not compatible to its mime type", invalidExtensionFiles);
        }
    }

    private static void checkDuplicateDocuments(List<InspectedDocument> inspectedDocuments) {
        Map<String, List<DocumentResponse>> checkDuplicateMap = new HashMap<>();
        for(InspectedDocument inspectedDocument : inspectedDocuments) {
            String checksum = inspectedDocument.getChecksum();
            DocumentResponse duplicateDocument = DocumentResponse.builder()
                .name(inspectedDocument.getDocument().getOriginalFilename())
                .checksum(checksum)
                .build();
            if (!checkDuplicateMap.containsKey(checksum)) {
                List<DocumentResponse> duplicateDocuments = new ArrayList<>();
                duplicateDocuments.add(duplicateDocument);
                checkDuplicateMap.put(checksum, duplicateDocuments);
            } else {
                List<DocumentResponse> duplicateDocuments = checkDuplicateMap.get(checksum);
                duplicateDocuments.add(duplicateDocument);
            }
        }

        if (checkDuplicateMap.size() < inspectedDocuments.size()) {
            List<List<DocumentResponse>> duplicateDocumentsList = new ArrayList<>();
            for(List<DocumentResponse> duplicateDocuments : checkDuplicateMap.values()) {
                if (duplicateDocuments.size() > 1) {
                    duplicateDocumentsList.add(duplicateDocuments);
                }
            }
            throw AppException.badRequest(ErrorCode.DUPLICATE_DOCUMENT_SUBMITTED, "must not submit duplicate documents", duplicateDocumentsList);
        }
    }
}
