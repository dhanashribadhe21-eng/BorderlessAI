

package com.borderlessai.borderlessai.repository;

import com.borderlessai.borderlessai.model.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatSessionRepository
        extends JpaRepository<ChatSession, Long> {
}

