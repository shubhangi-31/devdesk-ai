package com.devdesk.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AiTicketAnalysisRequest {

    @NotBlank(message = "Ticket title cannot be empty")
    @Size(max = 100, message = "Ticket title cannot exceed 100 characters")
    private String title;

    @NotBlank(message = "Ticket description cannot be empty")
    @Size(max = 1000, message = "Ticket description cannot exceed 1000 characters")
    private String description;
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}