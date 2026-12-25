

package com.borderlessai.borderlessai.service;

import com.borderlessai.borderlessai.model.ChatSession;
import com.borderlessai.borderlessai.repository.ChatSessionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatSessionService {

    private final ChatSessionRepository repository;

    public ChatSessionService(ChatSessionRepository repository) {
        this.repository = repository;
    }

    // Create new chat session
    public ChatSession createSession(String title) {
        return repository.save(new ChatSession(title));
    }

    // Get all chat sessions
    public List<ChatSession> getAllSessions() {
        return repository.findAll();
    }

    // Update chat title
    public void updateTitle(Long chatId, String question) {

        ChatSession session = repository.findById(chatId)
                .orElseThrow(() ->
                        new RuntimeException("Chat not found"));

        String title = question.length() > 35
                ? question.substring(0, 35) + "..."
                : question;

        session.setTitle(title);

        repository.save(session);
    }

    // Delete chat session
    public void deleteSession(Long chatId) {
        repository.deleteById(chatId);
    }
}
