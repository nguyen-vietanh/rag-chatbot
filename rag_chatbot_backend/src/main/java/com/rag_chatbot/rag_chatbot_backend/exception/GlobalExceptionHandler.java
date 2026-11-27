package com.rag_chatbot.rag_chatbot_backend.exception;

import java.time.Clock;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.rag_chatbot.rag_chatbot_backend.dto.FieldErrorDetail;
import com.rag_chatbot.rag_chatbot_backend.dto.response.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String VALIDATION_ERROR_MESSAGE = "validation error";

    Clock clock;

    @ExceptionHandler(AppException.class)
    public ResponseEntity<Object> handleAppException(AppException exception, WebRequest request) {
        ErrorResponse<Object> body = this.errorBody(exception.getStatus(), request)
            .message(exception.getResponseMessage())
            .code(exception.getCode())
            .detail(exception.getDetail())
            .build();
        return this.respond(exception, body, new HttpHeaders(), request);
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<Object> handleDisabledException(DisabledException exception, WebRequest request) {
        String email = exception.getAuthenticationRequest().getName();
        FieldErrorDetail fieldError = FieldErrorDetail.builder()
            .field("email")
            .code(ErrorCode.EMAIL_NOT_VERIFIED)
            .message("email not verified")
            .rejectedValue(email)
            .build();
        return this.handleAppException(AppException.fieldError(fieldError), request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Object> handleAuthenticationException(AuthenticationException exception, WebRequest request) {
        log.debug("authentication exception", exception);
        ErrorResponse<Object> body = this.errorBody(HttpStatus.UNAUTHORIZED, request)
            .message("authentication error")
            .code(ErrorCode.AUTHENTICATION_ERROR)
            .build();
        return this.respond(exception, body, new HttpHeaders(), request);
    }

    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<Object> handleMultipartException(MultipartException exception, WebRequest request) {
        return this.respondBadRequest(exception, ErrorCode.MULTIPART_REQUEST_PARSED_FAILED,
            "failed to parse multipart request", new HttpHeaders(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUncaughtException(Exception exception, WebRequest request) {
        return this.respondUnexpectedError(exception, request);
    }

    @Override
    protected ResponseEntity<Object> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException exception,
        HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return this.respondBadRequest(exception, ErrorCode.MAX_UPLOAD_SIZE_EXCEEDED,
            "must upload up to " + exception.getMaxUploadSize(), headers, request);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception,
        HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<FieldErrorDetail> fieldErrors = exception.getBindingResult().getFieldErrors().stream()
            .map(GlobalExceptionHandler::toFieldErrorDetail)
            .toList();
        ErrorResponse<Object> body = this.errorBody(HttpStatus.BAD_REQUEST, request)
            .message(VALIDATION_ERROR_MESSAGE)
            .code(ErrorCode.VALIDATION_ERROR)
            .detail(fieldErrors)
            .build();
        return this.respond(exception, body, headers, request);
    }

    @Override
    protected ResponseEntity<Object> handleMissingServletRequestPart(MissingServletRequestPartException exception,
        HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return this.respondBadRequest(exception, ErrorCode.MISSING_REQUIRED_REQUEST_PART,
            "missing required request part: " + exception.getRequestPartName(), headers, request);
    }

    private ResponseEntity<Object> respondBadRequest(Exception exception, String code, String message,
        HttpHeaders headers, WebRequest request) {
        ErrorResponse<Object> body = this.errorBody(HttpStatus.BAD_REQUEST, request).message(message).code(code).build();
        return this.respond(exception, body, headers, request);
    }

    private ResponseEntity<Object> respondUnexpectedError(Exception exception, WebRequest request) {
        log.error("uncaught exception", exception);
        ErrorResponse<Object> body = this.errorBody(HttpStatus.INTERNAL_SERVER_ERROR, request)
            .message("unexpected error")
            .code(HttpStatus.INTERNAL_SERVER_ERROR.name())
            .build();
        return this.respond(exception, body, new HttpHeaders(), request);
    }

    private ResponseEntity<Object> respond(Exception exception, ErrorResponse<Object> body, HttpHeaders headers,
        WebRequest request) {
        return this.handleExceptionInternal(exception, body, headers, HttpStatusCode.valueOf(body.getStatus()), request);
    }

    private ErrorResponse.ErrorResponseBuilder<Object> errorBody(HttpStatus status, WebRequest request) {
        HttpServletRequest servletRequest = ((ServletWebRequest) request).getRequest();
        return ErrorResponse.<Object>builder()
            .status(status.value())
            .path(servletRequest.getRequestURI())
            .method(servletRequest.getMethod())
            .timestamp(this.clock.instant());
    }

    private static FieldErrorDetail toFieldErrorDetail(FieldError fieldError) {
        String codedMessage = fieldError.getDefaultMessage();
        int separatorIndex = codedMessage.indexOf(":");
        return FieldErrorDetail.builder()
            .field(fieldError.getField())
            .code(codedMessage.substring(0, separatorIndex).trim())
            .message(codedMessage.substring(separatorIndex + 1).trim())
            .build();
    }
}
