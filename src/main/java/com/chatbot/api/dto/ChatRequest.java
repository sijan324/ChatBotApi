package com.chatbot.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Request body for sending a chat message")
public class ChatRequest {

    @NotBlank(message = "Message content is required")
    @Size(max = 16_384)
    @Schema(description = "User message content", example = "What is the capital of France?", requiredMode = Schema.RequiredMode.REQUIRED)
    private String message;

    @Size(max = 255)
    @Schema(description = "Optional session ID to continue a conversation; if omitted, a new conversation is started")
    private String sessionId;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
}
