package com.chatbot.api.config;

import com.chatbot.api.exception.OpenAiNotConfiguredException;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Configuration
public class OpenAiChatModelConfig {

    @Value("${spring.ai.openai.api-key:}")
    private String apiKey;

    @Bean
    public ChatModel chatModel() {
        if (StringUtils.hasText(apiKey)) {
            org.springframework.ai.openai.api.OpenAiApi openAiApi =
                    new org.springframework.ai.openai.api.OpenAiApi(apiKey);
            return new org.springframework.ai.openai.OpenAiChatModel(openAiApi);
        }
        return new ChatModel() {
            @Override
            public ChatResponse call(Prompt prompt) {
                throw new OpenAiNotConfiguredException();
            }

            @Override
            public org.springframework.ai.chat.prompt.ChatOptions getDefaultOptions() {
                return null;
            }
        };
    }
}
