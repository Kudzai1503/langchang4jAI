package com.langchang4j.aiagent.service.claim;


import com.langchang4j.aiagent.domain.Claim;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ClaimIngestionService {

    void ingestCsv(MultipartFile file) throws Exception;

    List<Claim> findAll();
}
