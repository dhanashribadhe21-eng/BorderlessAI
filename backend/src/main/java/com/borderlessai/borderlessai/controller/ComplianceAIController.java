
package com.borderlessai.borderlessai.controller;

import com.borderlessai.borderlessai.service.GeminiService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class ComplianceAIController {

    private final GeminiService geminiService;

    public ComplianceAIController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @PostMapping("/compliance")
    public ResponseEntity<Map<String, String>> analyzeCompliance(
            @RequestBody Map<String, String> request) {

        try {
            String company = request.get("company");
            String country = request.get("country");
            String industry = request.get("industry");
            String businessType = request.get("businessType");

            if (isBlank(company) || isBlank(country)
                    || isBlank(industry) || isBlank(businessType)) {

                return ResponseEntity.badRequest().body(
                    Map.of("error", "Please provide all business details.")
                );
            }

            String prompt = """
                You are BorderlessAI, a global compliance analyst.

                Analyze this business:

                Business Name: %s
                Country: %s
                Industry: %s
                Business Type: %s

                Provide a structured analysis with these sections:

                1. Applicable Regulations
                2. Potential Compliance Gaps
                3. Recommended Actions
                4. Risk Levels

                Explain each section using clear bullet points.

                Consider the selected country and industry.
                Do not invent laws, regulations or penalties.
                Clearly distinguish possible requirements from verified ones.
                Mention when official verification is necessary.
                """.formatted(
                    company, country, industry, businessType
                );

            List<Map<String, String>> history = List.of(
                Map.of(
                    "role", "user",
                    "text", prompt
                )
            );

            String answer = geminiService.askGemini(history);

            if (answer == null || answer.isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(
                    Map.of("error", "Gemini returned an empty response.")
                );
            }

            return ResponseEntity.ok(
                Map.of("analysis", answer)
            );

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                Map.of("error", "Compliance analysis failed: " + e.getMessage())
            );
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}


