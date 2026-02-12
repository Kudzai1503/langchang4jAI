package com.langchang4j.aiagent.service.claim;


import com.langchang4j.aiagent.domain.Claim;
import com.langchang4j.aiagent.repositrory.ClaimRepository;
import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.bean.HeaderColumnNameTranslateMappingStrategy;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class ClaimIngestionServiceImpl implements ClaimIngestionService {

    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingModel embeddingModel;
    private final ClaimRepository claimRepository;

    @Autowired
    public ClaimIngestionServiceImpl(EmbeddingStore<TextSegment> embeddingStore, EmbeddingModel embeddingModel, ClaimRepository claimRepository) {
        this.embeddingStore = embeddingStore;
        this.embeddingModel = embeddingModel;
        this.claimRepository = claimRepository;
    }

    private static HeaderColumnNameTranslateMappingStrategy<Claim> getClaimCSVRequestHeaderColumnNameTranslateMappingStrategy() {
        Map<String, String> mapping = new HashMap<>();
        mapping.put("ClaimID", "claimId");
        mapping.put("ClaimNumber", "claimNumber");
//        mapping.put("ClaimSource", "claimSource");
        mapping.put("ClaimStatus", "claimStatus");
        mapping.put("ClaimType", "claimType");
        mapping.put("GrossAmount", "grossAmount");
        mapping.put("Narrative", "narrative");
        mapping.put("NetAmount", "netAmount");
        mapping.put("PaidTo", "paidTo");
//        mapping.put("Received Date", "receivedDate");
//        mapping.put("ClaimShortFall", "claimShortFall");
//        mapping.put("ClaimDate", "claimDate");
//        mapping.put("DOC", "dateOfCommencement");
        mapping.put("PolicyStatus", "policyStatus");
        mapping.put("Suffix", "suffix");
        mapping.put("PolicyNumber", "policyNumber");
//        mapping.put("DOB", "dateOfBirth");
//        mapping.put("DependantType", "dependantType");
        mapping.put("FirstName", "firstName");
        mapping.put("Gender", "gender");
        mapping.put("LastName", "lastName");
//        mapping.put("MaritalStatus", "maritalStatus");
//        mapping.put("Title", "title");
        mapping.put("ApprovedAmount", "approvedAmount");
        mapping.put("AwardedAmount", "awardedAmount");
        mapping.put("BenefitName", "benefitName");
        mapping.put("ClaimedAmount", "claimedAmount");
        mapping.put("Code", "code");
//        mapping.put("Condition", "condition");
//        mapping.put("Description", "description");
//        mapping.put("LineItemStatus", "lineItemStatus");
        mapping.put("Quantity", "quantity");
//        mapping.put("ShortFall", "shortFall");
//        mapping.put("Treatment Date", "treatmentDate");
        mapping.put("Modifier Description", "modifierDescription");

        var strategy = new HeaderColumnNameTranslateMappingStrategy<Claim>();
        strategy.setType(Claim.class);
        strategy.setColumnMapping(mapping);
        return strategy;
    }

    @Override
    public void ingestCsv(MultipartFile file) throws Exception {
        if (file == null) throw new IllegalArgumentException("CSV file is required");

        var strategy = getClaimCSVRequestHeaderColumnNameTranslateMappingStrategy();

        try (var reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            List<Claim> claims = new CsvToBeanBuilder<Claim>(reader)
                    .withType(Claim.class)
                    .withMappingStrategy(strategy)
                    .build()
                    .parse();
           var savedClaims= claimRepository.saveAll(claims);
           log.info("Saved {} claims to DB", savedClaims.size());
           ingestAllClaims(savedClaims);
        }
    }


    @Override
    public List<Claim> findAll() {
        log.info("Fetching all claims from DB");
        return claimRepository.findAll();
    }


    private void ingestAllClaims(List<Claim> claims) {
        log.info("Starting ingestion for {} claims...", claims.size());

        List<Document> documents = claims.stream()
                .filter(c -> c.getNarrative() != null && !c.getNarrative().isBlank())
                .map(this::toDocument)
                .toList();
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .documentSplitter(DocumentSplitters.recursive(500, 50))
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .build();

        log.info("Processing embeddings locally via Ollama. This may take a minute...");
        ingestor.ingest(documents);
        log.info("Ingestion complete!");
    }
    private Document toDocument(Claim claim) {
        String content = buildContentFromClaims(claim);
        var metadata = new Metadata();
        metadata.put("claimId", claim.getClaimId());
        metadata.put("policyNumber", claim.getPolicyNumber());
        metadata.put("claimType", claim.getClaimType());
        metadata.put("claimStatus", claim.getClaimStatus());
        metadata.put("netAmount", claim.getNetAmount().toString());
        metadata.put("paidTo", claim.getPaidTo());

        return Document.from(content,metadata);
    }
    private String buildContentFromClaims(Claim claim) {
        return """
                Claim ID: %s
                Claim Type: %s
                Claim Status: %s
                Benefit Name: %s
                Condition: %s
                Description: %s
                Narrative: %s
                Modifier Description: %s
                Paid To: %s
                Gross Amount: %s
                Net Amount: %s
                Approved Amount: %s
                Awarded Amount: %s
                Claim Date: %s
                First Name: %s
                Last Name: %s
                Gender: %s
                Title: %s
                Policy Number: %s
                Policy Status: %s
                Code: %s
                
                """.formatted(
                        claim.getClaimId(),
                claim.getClaimType(),
                claim.getClaimStatus(),
                claim.getBenefitName(),
                claim.getCondition(),
                claim.getDescription(),
                claim.getNarrative(),
                claim.getModifierDescription(),
                claim.getPaidTo(),
                claim.getGrossAmount(),
                claim.getNetAmount(),
                claim.getApprovedAmount(),
                claim.getAwardedAmount(),
                claim.getClaimDate(),
                claim.getFirstName(),
                claim.getLastName(),
                claim.getGender(),
                claim.getTitle(),
                claim.getPolicyNumber(),
                claim.getPolicyStatus(),
                claim.getCode()
        );
    }
}
