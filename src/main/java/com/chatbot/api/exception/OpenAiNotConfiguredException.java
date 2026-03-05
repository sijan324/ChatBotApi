package com.chatbot.api.exception;

public class OpenAiNotConfiguredException extends RuntimeException {

    public OpenAiNotConfiguredException() {
        super("OpenAI API key is not configured. Set the environment variable OPENAI_API_KEY or the property spring.ai.openai.api-key.");
    }
}
