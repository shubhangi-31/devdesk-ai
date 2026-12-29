package com.devdesk.ai.service.ai;

import com.devdesk.ai.dto.AiTicketAnalysisResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AiTicketService {

    private final ChatClient chatClient;

    public AiTicketService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public AiTicketAnalysisResponse analyzeTicket(
            String title,
            String description) {

        String prompt = """
            You are a technical support ticket analyst.

            Analyze the following support ticket.

            Ticket title: %s
            Ticket description: %s

            Identify the most appropriate category from:
            BACKEND, FRONTEND, DATABASE, AUTHENTICATION,
            PAYMENT, INFRASTRUCTURE, OTHER.

            Assign a priority based on the impact:

            LOW: Minor issue with little impact.
            MEDIUM: Limited functionality affected.
            HIGH: Important functionality affected.
            CRITICAL: Major functionality unavailable or severe impact.

            Return a concise explanation for your recommendation.
            """.formatted(title, description);

        return chatClient.prompt()
                .user(prompt)
                .call()
                .entity(AiTicketAnalysisResponse.class);
    }

}