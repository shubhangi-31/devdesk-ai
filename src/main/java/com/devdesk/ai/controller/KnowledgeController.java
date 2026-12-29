package com.devdesk.ai.controller;

import com.devdesk.ai.dto.*;
import com.devdesk.ai.service.knowledge.KnowledgeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    public KnowledgeController(KnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public KnowledgeResponse addKnowledge(
            @Valid @RequestBody CreateKnowledgeRequest request) {

        return knowledgeService.addKnowledge(request);
    }

    @PostMapping("/search")
    public KnowledgeSearchResponse searchKnowledge(
            @Valid @RequestBody KnowledgeSearchRequest request) {

        return knowledgeService.searchKnowledge(request.getQuery());
    }

    @PostMapping("/ask")
    public RagResponse askQuestion(
            @Valid @RequestBody KnowledgeSearchRequest request) {

        return knowledgeService.askQuestion(request.getQuery());
    }


}
