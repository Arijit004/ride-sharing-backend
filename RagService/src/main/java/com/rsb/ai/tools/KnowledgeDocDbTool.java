package com.rsb.ai.tools;

import com.rsb.ai.entity.KnowledgeDocument;
import com.rsb.ai.service.KnowledgeDocService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KnowledgeDocDbTool {

    private final KnowledgeDocService  knowledgeDocService;

    @Tool(description = "this tool helps llm to create new docs")
    public KnowledgeDocument createDocs(@ToolParam(description = "this docs will be used as reference for llm") KnowledgeDocument knowledgeDocument) {
        try{
            System.out.println("creating docs");
            System.out.println(knowledgeDocument);
            return knowledgeDocService.create(knowledgeDocument);
        }
        catch(Exception e){
            e.printStackTrace();
            throw new RuntimeException("failed to create docs : "+e.getMessage());
        }
    }

}
