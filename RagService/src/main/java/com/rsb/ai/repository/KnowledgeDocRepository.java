package com.rsb.ai.repository;

import com.rsb.ai.entity.KnowledgeDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface KnowledgeDocRepository extends JpaRepository<KnowledgeDocument, UUID> {
}
