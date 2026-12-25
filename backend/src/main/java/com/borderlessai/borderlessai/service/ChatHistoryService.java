
package com.borderlessai.borderlessai.service;

import com.borderlessai.borderlessai.model.ChatMessage;
import com.borderlessai.borderlessai.repository.ChatMessageRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatHistoryService {

    private final ChatMessageRepository repository;

    public ChatHistoryService(ChatMessageRepository repository) {
        this.repository = repository;
    }

    public ChatMessage saveMessage(
            Long chatId,
            String role,
            String message) {

        ChatMessage chatMessage =
                new ChatMessage(chatId, role, message);

        return repository.save(chatMessage);
    }

    public List<ChatMessage> getChatHistory(Long chatId) {

        return repository.findByChatIdOrderByIdAsc(chatId);
    }
}
