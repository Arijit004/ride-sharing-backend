package com.rsb.ai.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "knowledge_documents")
@Getter
@Setter
public class KnowledgeDocument {

    @Id
    private UUID id;

    private String source;

    @Column(columnDefinition = "TEXT")
    private String content;

    private Instant createdAt;
}
