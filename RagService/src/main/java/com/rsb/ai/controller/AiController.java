package com.rsb.ai.controller;

import com.rsb.ai.service.AiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rsb/ai")
@Tag(name = "Ai APIs", description = "Operations related to llm")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    //taking conversationId from header as well to store separate conversations...
    @Operation(summary = "Get response from llm")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Llm responded successfully")
    })
    @GetMapping
    public ResponseEntity<?> getResponse(@RequestBody String query, @RequestHeader("ConversationId") String conversationId){
        return ResponseEntity.ok(aiService.getResponseFromLLM(query, conversationId));
    }

}
