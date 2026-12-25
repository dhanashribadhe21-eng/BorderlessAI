

package com.borderlessai.borderlessai.controller;

import com.borderlessai.borderlessai.model.ChatMessage;
import com.borderlessai.borderlessai.model.ChatSession;
import com.borderlessai.borderlessai.service.GeminiService;
import com.borderlessai.borderlessai.service.ChatHistoryService;
import com.borderlessai.borderlessai.service.ChatSessionService;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class GeminiController {

    private final GeminiService geminiService;
    private final ChatHistoryService chatHistoryService;
    private final ChatSessionService chatSessionService;

    public GeminiController(
            GeminiService geminiService,
            ChatHistoryService chatHistoryService,
            ChatSessionService chatSessionService) {

        this.geminiService = geminiService;
        this.chatHistoryService = chatHistoryService;
        this.chatSessionService = chatSessionService;
    }

    @PostMapping("/sessions")
    public ChatSession createSession(
            @RequestBody Map<String, String> request) {

        String title = request.getOrDefault("title", "New Chat");

        return chatSessionService.createSession(title);
    }

    @GetMapping("/sessions")
    public List<ChatSession> getAllSessions() {

        return chatSessionService.getAllSessions();
    }

    @PostMapping("/ask")
    public Map<String, String> askGemini(
            @RequestBody Map<String, Object> request) {

        Long chatId = Long.valueOf(
                request.get("chatId").toString()
        );

        List<Map<String, String>> history =
                (List<Map<String, String>>) request.get("history");

        String question =
                history.get(history.size() - 1).get("text");

        chatSessionService.updateTitle(chatId, question);

        chatHistoryService.saveMessage(
                chatId, "user", question
        );

        String answer = geminiService.askGemini(history);

        chatHistoryService.saveMessage(
                chatId, "model", answer
        );

        return Map.of("answer", answer);
    }

    @GetMapping("/history/{chatId}")
    public List<ChatMessage> getChatHistory(
            @PathVariable Long chatId) {

        return chatHistoryService.getChatHistory(chatId);
    }

    // Delete Chat API
    @DeleteMapping("/sessions/{chatId}")
    public Map<String, String> deleteSession(
            @PathVariable Long chatId) {

        chatSessionService.deleteSession(chatId);

        return Map.of("message", "Chat deleted successfully");
    }
}
