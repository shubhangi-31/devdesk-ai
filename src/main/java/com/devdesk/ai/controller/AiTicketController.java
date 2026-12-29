package com.devdesk.ai.controller;

import com.devdesk.ai.dto.AiTicketAnalysisRequest;
import com.devdesk.ai.dto.AiTicketAnalysisResponse;
import com.devdesk.ai.service.ai.AiTicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "AI Ticket Analysis",
        description = "AI-powered ticket classification and priority recommendation APIs"
)
@RestController
@RequestMapping("/api/ai/tickets")
public class AiTicketController {

    private final AiTicketService aiTicketService;

    public AiTicketController(AiTicketService aiTicketService) {
        this.aiTicketService = aiTicketService;
    }

    @Operation(
            summary = "Analyze ticket using AI",
            description = "Uses Google Gemini to analyze a ticket's title and description, automatically suggest a ticket category and priority, and provide reasoning for the recommendations."
    )
    @PostMapping("/analyze")
    public ResponseEntity<AiTicketAnalysisResponse> analyzeTicket(
            @Valid @RequestBody AiTicketAnalysisRequest request) {

        AiTicketAnalysisResponse response =
                aiTicketService.analyzeTicket(
                        request.getTitle(),
                        request.getDescription()
                );

        return ResponseEntity.ok(response);
    }
}
