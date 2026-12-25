
package com.borderlessai.borderlessai.controller;

import com.borderlessai.borderlessai.service.GeminiService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class RiskAIController {

    private final GeminiService geminiService;

    public RiskAIController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @PostMapping("/classify-risk")
    public Map<String, String> classifyRisk(
            @RequestBody Map<String, String> request) {

        String country = request.get("country");
        String industry = request.get("industry");
        String gap = request.get("gap");

        String prompt = """
            You are BorderlessAI, a compliance risk assessment assistant.

            Analyze the following compliance gap:

            Country: %s
            Industry: %s
            Compliance Gap: %s

            Classify the risk as exactly one of:
            High, Medium, Low.

            Return your answer in this exact format:

            Risk Level: High/Medium/Low
            Reason: Explain why this risk has this level.
            Recommended Action: Explain what action should be taken.

            Consider the country's regulatory environment.
            Do not invent laws or penalties.
            Clearly mention when official verification is needed.
            """.formatted(country, industry, gap);

        List<Map<String, String>> history = List.of(
            Map.of("role", "user", "text", prompt)
        );

        String answer = geminiService.askGemini(history);

        return Map.of("analysis", answer);
    }
}
