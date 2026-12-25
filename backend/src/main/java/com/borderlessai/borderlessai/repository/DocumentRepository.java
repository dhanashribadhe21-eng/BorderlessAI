
package com.borderlessai.borderlessai.repository;

import com.borderlessai.borderlessai.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentRepository
        extends JpaRepository<Document, String> {
}
