package com.langchang4j.aiagent.service.pdf;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;


public interface PdfSummaryService {

     String summarizePdf(MultipartFile multipartFile, String chatId) throws IOException ;
}