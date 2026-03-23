package com.rsb.ai.service;

import com.rsb.ai.tools.KnowledgeDocDbTool;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AiService {

    private final ChatClient chatClient;
    private final KnowledgeDocDbTool knowledgeDocDbTool;

    @Value("classpath:/prompts/system_prompt.st")
    private Resource systemPromptResource;

    public String getResponseFromLLM(String query, String conversationId){
        return chatClient
                .prompt()
                .advisors(advisorSpec->advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId))
                .tools(knowledgeDocDbTool)
                .system(systemPromptResource)
                .user(query)
                .call()
                .content();
    }

}
