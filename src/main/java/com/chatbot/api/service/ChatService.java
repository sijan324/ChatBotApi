package com.chatbot.api.service;

import com.chatbot.api.config.ChatConfig;
import com.chatbot.api.dto.ChatRequest;
import com.chatbot.api.dto.ChatResponse;
import com.chatbot.api.entity.ConversationMessage;
import com.chatbot.api.repository.ConversationMessageRepository;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private static final String DEFAULT_SYSTEM_PROMPT = "You are a helpful, concise assistant.";

    private final ChatModel chatModel;
    private final ConversationMessageRepository messageRepository;
    private final ChatConfig chatConfig;

    public ChatService(ChatModel chatModel,
                       ConversationMessageRepository messageRepository,
                       ChatConfig chatConfig) {
        this.chatModel = chatModel;
        this.messageRepository = messageRepository;
        this.chatConfig = chatConfig;
    }

    @Transactional
    public ChatResponse chat(ChatRequest request) {
        String sessionId = request.getSessionId() != null && !request.getSessionId().isBlank()
                ? request.getSessionId()
                : UUID.randomUUID().toString();

        List<ConversationMessage> history = messageRepository.findBySessionIdOrderByCreatedAtDesc(
                sessionId,
                org.springframework.data.domain.PageRequest.of(0, chatConfig.getMaxContextMessages())
        );
        // Repository returns desc; we need chronological order for the prompt
        List<Message> promptMessages = new ArrayList<>();
        promptMessages.add(new SystemMessage(DEFAULT_SYSTEM_PROMPT));

        for (int i = history.size() - 1; i >= 0; i--) {
            ConversationMessage m = history.get(i);
            promptMessages.add(toSpringAiMessage(m));
        }
        promptMessages.add(new UserMessage(request.getMessage()));

        Prompt prompt = new Prompt(promptMessages);
        String assistantReply = chatModel.call(prompt).getResult().getOutput().getContent();

        ConversationMessage userMsg = new ConversationMessage(sessionId, ConversationMessage.MessageRole.USER, request.getMessage());
        ConversationMessage assistantMsg = new ConversationMessage(sessionId, ConversationMessage.MessageRole.ASSISTANT, assistantReply);
        messageRepository.save(userMsg);
        messageRepository.save(assistantMsg);

        return new ChatResponse(assistantReply, sessionId);
    }

    private static Message toSpringAiMessage(ConversationMessage m) {
        return switch (m.getRole()) {
            case USER -> new UserMessage(m.getContent());
            case ASSISTANT -> new AssistantMessage(m.getContent());
            case SYSTEM -> new SystemMessage(m.getContent());
        };
    }
}
