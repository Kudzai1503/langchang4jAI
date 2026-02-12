package com.langchang4j.aiagent.controller;

import com.langchang4j.aiagent.service.pdf.PdfSummaryService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/documents")
public class SummarizerController {

    private final PdfSummaryService pdfSummaryService;

    public SummarizerController(PdfSummaryService pdfSummaryService) {
        this.pdfSummaryService = pdfSummaryService;
    }

    @PostMapping(value = "summarize", consumes = "multipart/form-data")
    public String uploadAndSummarize(@RequestParam("file") MultipartFile file, @RequestParam(value = "chatId", required = false) String chatId) {
        try {
            return pdfSummaryService.summarizePdf(file, chatId);
        } catch (IOException e) {
            return "Failed to process PDF: " + e.getMessage();
        }
    }
}
