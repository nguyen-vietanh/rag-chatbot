package com.rag_chatbot.rag_chatbot_backend.exception;

import java.util.List;

import org.springframework.http.HttpStatus;

import com.rag_chatbot.rag_chatbot_backend.dto.FieldErrorDetail;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AppException extends RuntimeException {

    private static final String VALIDATION_ERROR_MESSAGE = "validation error";

    HttpStatus status;
    String code;
    String responseMessage;
    transient Object detail;

    private AppException(HttpStatus status, String code, String responseMessage, Object detail) {
        super(code);
        this.status = status;
        this.code = code;
        this.responseMessage = responseMessage;
        this.detail = detail;
    }

    public static AppException badRequest(String code, String responseMessage) {
        return new AppException(HttpStatus.BAD_REQUEST, code, responseMessage, null);
    }

    public static AppException badRequest(String code, String responseMessage, Object detail) {
        return new AppException(HttpStatus.BAD_REQUEST, code, responseMessage, detail);
    }

    public static AppException notFound(String code, String responseMessage) {
        return new AppException(HttpStatus.NOT_FOUND, code, responseMessage, null);
    }

    public static AppException fieldError(FieldErrorDetail fieldError) {
        return badRequest(ErrorCode.VALIDATION_ERROR, VALIDATION_ERROR_MESSAGE, List.of(fieldError));
    }
}
