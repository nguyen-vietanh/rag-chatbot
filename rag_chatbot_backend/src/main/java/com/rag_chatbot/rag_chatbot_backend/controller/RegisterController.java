package com.rag_chatbot.rag_chatbot_backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rag_chatbot.rag_chatbot_backend.dto.request.RegisterRequest;
import com.rag_chatbot.rag_chatbot_backend.dto.request.VerifyEmailRequest;
import com.rag_chatbot.rag_chatbot_backend.dto.response.SuccessResponse;
import com.rag_chatbot.rag_chatbot_backend.dto.response.UserResponse;
import com.rag_chatbot.rag_chatbot_backend.service.auth.RegisterService;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@RestController
@RequestMapping("/api/register")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RegisterController {

    RegisterService registerService;
    
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest registerRequest) {
        UserResponse registerResponse = this.registerService.register(registerRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(SuccessResponse.<UserResponse>builder()
                .status(HttpStatus.CREATED.value())
                .message("register success. verfication email sent")
                .data(registerResponse)
                .build());
    }

    @PostMapping(path = "/verify-email", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<SuccessResponse<UserResponse>> verifyEmail(@Valid @RequestBody VerifyEmailRequest verifyEmailRequest) {
        UserResponse verifyEmailResponse = this.registerService.verifyEmail(verifyEmailRequest);
        return ResponseEntity.status(HttpStatus.OK)
            .body(SuccessResponse.<UserResponse>builder()
                .status(HttpStatus.OK.value())
                .message("verify email success. you can login now")
                .data(verifyEmailResponse)
                .build());
    }
}
