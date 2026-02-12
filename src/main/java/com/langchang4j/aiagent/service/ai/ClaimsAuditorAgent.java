package com.langchang4j.aiagent.service.ai;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.spring.AiService;

@AiService
public interface ClaimsAuditorAgent {
    @SystemMessage("You are a claims auditor. Analyze this claim data for errors or fraud.")
    String audit(String claimData);
}