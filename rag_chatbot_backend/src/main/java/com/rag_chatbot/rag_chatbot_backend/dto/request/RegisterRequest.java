package com.rag_chatbot.rag_chatbot_backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RegisterRequest {
    
    @NotBlank(message = "BLANK_EMAIL: email must not be blank")
    @Email(message = "INVALID_EMAIL_FORMAT: invalid email format")
    @Size(max = 255, message = "EMAIL_MAXLEN_EXCEEDED: email must have {max} characters at most")
    String email;

    @NotBlank(message = "BLANK_PASSWORD: password must not be blank")
    @Size(min = 12, message = "INVALID_PASSWORD_MINLEN: password must have {min} characters at least")
    String password;
}
