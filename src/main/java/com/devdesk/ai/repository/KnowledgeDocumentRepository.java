
package com.devdesk.ai.repository;

import com.devdesk.ai.entity.KnowledgeDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface KnowledgeDocumentRepository
        extends MongoRepository<KnowledgeDocument, String> {
}
