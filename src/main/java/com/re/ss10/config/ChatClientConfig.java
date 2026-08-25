package com.re.ss10.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClient.Builder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cấu hình ChatClient cho môi trường cloud (OpenRouter / OpenAI-compatible).
 * Dùng ChatClient.Builder source bean có sẵn của Spring AI.
 */
@Configuration
public class ChatClientConfig {

    @Bean
    public ChatClient chatClient(Builder builder) {
        return builder.build();
    }
}