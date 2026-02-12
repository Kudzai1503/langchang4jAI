package com.langchang4j.aiagent.service.ai;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

@AiService
public interface SupervisorAgent {

    @SystemMessage("""
        You are the Head Auditor. You have two assistants: 
        1. A Summarizer for long texts.
        2. A Claims Auditor for deep analysis.
        
        Analyze the user's request and delegate the work to the appropriate assistant.
        Do not do the work yourself. Just report back what your assistants found.
        """)
    String handleRequest(@UserMessage String message);
}