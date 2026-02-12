package com.langchang4j.aiagent.service.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

@AiService
public interface PDFSummarizeAgent {
    @SystemMessage("""
        You are a document specialist. Your ONLY task is to summarize the provided text.
        Structure your response as follows:
        - **One-sentence overview**: A high-level summary.
        - **Key Points**: 3-5 bullet points of the most important facts.
        - **Conclusion**: A brief final takeaway.
        If the text is not a document or is empty, simply say 'No valid content found.'
        """)
    String summarizeDoc(@UserMessage String documentContent, @MemoryId String memoryId);
}
