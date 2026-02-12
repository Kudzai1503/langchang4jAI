package com.langchang4j.aiagent.service.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

@AiService
public interface ClaimAgent {
    
    @SystemMessage("""
        You are a claims auditor. Use the provided claim data and metadata 
        to answer questions. If you don't know the answer, say you don't know.
        Always mention the Claim ID when discussing a specific claim.
        """)
    String chat(@MemoryId String memoryId,@UserMessage String userMessage);


    @SystemMessage("""
        You are the Head Auditor. You have two assistants: 
        1. A Summarizer for long texts.
        2. A Claims Auditor for deep analysis.
        
        Analyze the user's request and delegate the work to the appropriate assistant.
        Do not do the work yourself. Just report back what your assistants found.
        """)
    String handleRequest(@UserMessage String message);



}