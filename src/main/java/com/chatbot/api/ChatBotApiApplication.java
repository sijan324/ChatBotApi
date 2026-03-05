package com.chatbot.api;

import org.springframework.ai.autoconfigure.openai.OpenAiAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(exclude = OpenAiAutoConfiguration.class)
public class ChatBotApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChatBotApiApplication.class, args);
    }
}
