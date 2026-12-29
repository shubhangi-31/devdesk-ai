package com.devdesk.ai.controller;

import com.devdesk.ai.dto.AiTicketAnalysisRequest;
import com.devdesk.ai.dto.AiTicketAnalysisResponse;
import com.devdesk.ai.service.ai.AiTicketService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai/tickets")
public class AiTicketController {

    private final AiTicketService aiTicketService;

    public AiTicketController(AiTicketService aiTicketService) {
        this.aiTicketService = aiTicketService;
    }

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
