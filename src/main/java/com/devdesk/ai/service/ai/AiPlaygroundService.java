package com.devdesk.ai.service.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AiPlaygroundService {

    private final ChatClient chatClient;

    public AiPlaygroundService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public String askGemini(String question) {

        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}
