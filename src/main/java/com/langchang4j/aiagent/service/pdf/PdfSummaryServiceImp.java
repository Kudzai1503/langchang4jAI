package com.langchang4j.aiagent.service.pdf;

import com.langchang4j.aiagent.service.ai.PDFSummarizeAgent;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
@Service
public class PdfSummaryServiceImp implements PdfSummaryService  {
    private final PDFSummarizeAgent summarize;

    public PdfSummaryServiceImp(PDFSummarizeAgent summarize) {
        this.summarize = summarize;
    }


    @Override
    public String summarizePdf(MultipartFile multipartFile, String chatId) throws IOException {
        Path tempFile = Files.createTempFile("summary-upload-", ".pdf");
        try {
            multipartFile.transferTo(tempFile.toFile());
            Document document = FileSystemDocumentLoader.loadDocument(
                    tempFile,
                    new ApachePdfBoxDocumentParser()
            );
            return summarize.summarizeDoc(document.text(), chatId);

        } finally {

            Files.deleteIfExists(tempFile);
        }
    }
}
