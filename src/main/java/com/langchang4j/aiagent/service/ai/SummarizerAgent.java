package com.langchang4j.aiagent.service.ai;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.spring.AiService;

@AiService
public interface SummarizerAgent {
    @SystemMessage("You are a summarization expert. Condense the text into 3 bullet points.")
    String summarize(String text);
}