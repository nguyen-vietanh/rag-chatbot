package com.rag_chatbot.rag_chatbot_backend.service.document;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import org.springframework.web.multipart.MultipartFile;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DocumentChecksumUtils {

    public static String createDocumentChecksum(MultipartFile document) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            try (InputStream inputStream = new DigestInputStream(document.getInputStream(), messageDigest)) {
                inputStream.transferTo(OutputStream.nullOutputStream());
            }
            return HexFormat.of().formatHex(messageDigest.digest());
        } catch (NoSuchAlgorithmException noSuchAlgorithmException) {
            throw new RuntimeException("exception occurs while creating document checksum: SHA-256 algorithm is not available", noSuchAlgorithmException);
        } catch (IOException ioException) {
            throw new UncheckedIOException("exception occurs while creating document checksum", ioException);
        }
    }
}
