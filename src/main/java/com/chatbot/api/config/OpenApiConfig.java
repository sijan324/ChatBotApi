package com.chatbot.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private int serverPort;

    @Bean
    public OpenAPI chatbotOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("ChatBot API")
                        .description("REST API for AI-powered chatbot using OpenAI GPT-4. Supports conversation history and rate limiting.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("ChatBot API Support"))
                        .license(new License()
                                .name("MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Local server")));
    }
}
