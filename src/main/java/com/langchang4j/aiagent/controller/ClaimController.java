package com.langchang4j.aiagent.controller;

import com.langchang4j.aiagent.service.ai.ClaimAgent;
import com.langchang4j.aiagent.service.claim.ClaimIngestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimIngestionService claimService;
    private final ClaimAgent claimAgent;

    @Autowired
    public ClaimController(ClaimIngestionService claimService, ClaimAgent claimAgent) {
        this.claimService = claimService;
        this.claimAgent = claimAgent;
    }

    @PostMapping(value = "upload/csv", consumes = "multipart/form-data")
    public String ingest(@RequestParam("file") MultipartFile file) throws Exception {
        claimService.ingestCsv(file);
        return "Ingestion started check logs for progress.";
    }

    @GetMapping("/ask")
    public String ask(@RequestParam(value = "123")String memoryId, @RequestParam(value = "question", defaultValue = "Are they any claims.") String question) {
        return  claimAgent.chat(memoryId,question);
    }
}