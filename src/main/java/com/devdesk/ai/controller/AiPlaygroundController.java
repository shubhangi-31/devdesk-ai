
package com.devdesk.ai.controller;

import com.devdesk.ai.service.ai.AiPlaygroundService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiPlaygroundController {

    private final AiPlaygroundService aiPlaygroundService;

    public AiPlaygroundController(AiPlaygroundService aiPlaygroundService) {
        this.aiPlaygroundService = aiPlaygroundService;
    }

    @GetMapping("/ask")
    public String askGemini(@RequestParam String question) {
        return aiPlaygroundService.askGemini(question);
    }
}
