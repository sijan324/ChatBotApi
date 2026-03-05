package com.chatbot.api.controller;

import com.chatbot.api.dto.ChatRequest;
import com.chatbot.api.dto.ChatResponse;
import com.chatbot.api.service.ChatService;
import com.chatbot.api.service.RateLimitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chat")
@Tag(name = "Chat", description = "AI chatbot conversation endpoints")
public class ChatController {

    private final ChatService chatService;
    private final RateLimitService rateLimitService;

    public ChatController(ChatService chatService, RateLimitService rateLimitService) {
        this.chatService = chatService;
        this.rateLimitService = rateLimitService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Send a message", description = "Sends a user message to the AI and returns the assistant reply. Optionally provide sessionId to continue a conversation.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Success",
                    content = @Content(schema = @Schema(implementation = ChatResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "429", description = "Rate limit exceeded (10 requests/minute)"),
            @ApiResponse(responseCode = "500", description = "Server or OpenAI error")
    })
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request,
                                             HttpServletRequest httpRequest) {
        String rateLimitKey = resolveRateLimitKey(httpRequest);
        rateLimitService.consumeOrThrow(rateLimitKey);

        ChatResponse response = chatService.chat(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Prefer X-Forwarded-For (when behind a proxy) or X-User-Id header; fallback to remote address.
     */
    private String resolveRateLimitKey(HttpServletRequest request) {
        String userId = request.getHeader("X-User-Id");
        if (userId != null && !userId.isBlank()) {
            return "user:" + userId.trim();
        }
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return "ip:" + forwarded.split(",")[0].trim();
        }
        return "ip:" + (request.getRemoteAddr() != null ? request.getRemoteAddr() : "unknown");
    }
}
