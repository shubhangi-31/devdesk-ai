package com.devdesk.ai.dto;

import com.devdesk.ai.entity.TicketPriority;

public class AiTicketAnalysisResponse {

    private String category;
    private TicketPriority priority;
    private String reasoning;


    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public TicketPriority getPriority() {
        return priority;
    }

    public void setPriority(TicketPriority priority) {
        this.priority = priority;
    }

    public String getReasoning() {
        return reasoning;
    }

    public void setReasoning(String reasoning) {
        this.reasoning = reasoning;
    }
}
