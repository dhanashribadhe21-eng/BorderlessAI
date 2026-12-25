
package com.borderlessai.borderlessai.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    @Value("${google.api.key}")
    private String apiKey;

    private final RestClient restClient = RestClient.create();

    public String askGemini(List<Map<String, String>> history) {

        String url =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent";

        boolean documentAnalysis = history.stream()
            .anyMatch(message ->
                message.getOrDefault("text", "")
                    .contains("Analyze the following uploaded document")
            );

        String systemPrompt;

        if (documentAnalysis) {

            systemPrompt = """
                You are an expert AI Global Compliance Analyst
                working for BorderlessAI.

                Analyze the uploaded document carefully.

                Provide a detailed and complete analysis.
                Do not limit your response to a few sentences.

                Use all these six sections:

                1. Document Summary
                2. Important Rules and Regulations
                3. Potential Compliance Gaps
                4. Data Protection and Privacy Issues
                5. Legal and Regulatory Risks
                6. Recommended Actions

                Explain every section clearly.
                Use bullet points wherever appropriate.

                If a section is not relevant to the document,
                clearly mention that.

                Do not invent laws, regulations or penalties.
                Mention when official legal verification is required.
                """;

        } else {

            systemPrompt = """
                You are BorderlessAI, a global compliance assistant.

                1. Give short, direct and specific answers.
                2. Answer only what the user asks.
                3. Use simple English.
                4. Keep normal chat answers within 2 to 5 sentences.
                5. Mention the relevant country when discussing regulations.
                6. If unsure, clearly say so.
                7. Do not provide unverified legal advice.
                """;
        }

        List<Map<String, Object>> contents = new ArrayList<>();

        for (Map<String, String> message : history) {

            String role = message.get("role");
            String text = message.get("text");

            if (role == null || text == null) {
                continue;
            }

            contents.add(Map.of(
                "role", role,
                "parts", List.of(
                    Map.of("text", text)
                )
            ));
        }

        Map<String, Object> request = Map.of(
            "system_instruction", Map.of(
                "parts", List.of(
                    Map.of("text", systemPrompt)
                )
            ),
            "contents", contents,
            "generationConfig", Map.of(
                "maxOutputTokens", 8192,
                "temperature", 0.3
            )
        );

        Map response = restClient.post()
            .uri(url)
            .header("x-goog-api-key", apiKey)
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .retrieve()
            .body(Map.class);

        if (response == null || !response.containsKey("candidates")) {
            throw new RuntimeException(
                "No response received from Gemini."
            );
        }

        List candidates = (List) response.get("candidates");

        if (candidates == null || candidates.isEmpty()) {
            throw new RuntimeException(
                "Gemini returned no analysis."
            );
        }

        Map candidate = (Map) candidates.get(0);

        // Check why Gemini stopped generating
        String finishReason = String.valueOf(
            candidate.get("finishReason")
        );

        System.out.println(
            "GEMINI FINISH REASON: " + finishReason
        );

        Map content = (Map) candidate.get("content");

        if (content == null || content.get("parts") == null) {
            throw new RuntimeException(
                "Gemini response content is empty."
            );
        }

        List parts = (List) content.get("parts");

        StringBuilder answer = new StringBuilder();

        for (Object obj : parts) {

            Map part = (Map) obj;

            if (part.get("text") != null) {
                answer.append(part.get("text").toString());
            }
        }

        if (answer.length() == 0) {
            throw new RuntimeException(
                "Gemini returned empty analysis."
            );
        }

        return answer.toString();
    }
}


