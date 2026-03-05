package com.chatbot.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response from the chat endpoint")
public class ChatResponse {

    @Schema(description = "Assistant reply text")
    private String reply;

    @Schema(description = "Session ID for this conversation; use in subsequent requests to maintain context")
    private String sessionId;

    public ChatResponse() {
    }

    public ChatResponse(String reply, String sessionId) {
        this.reply = reply;
        this.sessionId = sessionId;
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
}
