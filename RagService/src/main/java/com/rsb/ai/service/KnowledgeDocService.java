package com.rsb.ai.service;

import com.rsb.ai.entity.KnowledgeDocument;
import com.rsb.ai.repository.KnowledgeDocRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KnowledgeDocService {

    private final KnowledgeDocRepository knowledgeDocRepository;

    //create knowledgeDoc
    @Transactional
    public KnowledgeDocument create(KnowledgeDocument knowledgeDocument) {
        return knowledgeDocRepository.save(knowledgeDocument);
    }
    
}
