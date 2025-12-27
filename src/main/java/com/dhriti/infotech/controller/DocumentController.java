package com.dhriti.infotech.controller;

import com.dhriti.infotech.service.DocumentParserService;
import com.dhriti.infotech.service.EmbeddingService;
import com.dhriti.infotech.service.MedicalDocumentService;
import com.dhriti.infotech.utils.TextChunker;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentParserService parser;
    private final TextChunker chunker;
    private final EmbeddingService embeddingService;
    private final MedicalDocumentService medicalDocumentService;

    public DocumentController(DocumentParserService parser, TextChunker chunker, EmbeddingService embeddingService, MedicalDocumentService medicalDocumentService) {
        this.parser = parser;
        this.chunker = chunker;
        this.embeddingService = embeddingService;
        this.medicalDocumentService = medicalDocumentService;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> upload(
            @RequestParam UUID patientId,
            @RequestParam MultipartFile file) {

        String text = parser.extractText(file);
        if (text == null || text.isBlank()) {
            return ResponseEntity.badRequest()
                    .body("Uploaded file contains no readable text");
        }


        String hash = DigestUtils.sha256Hex(text);

        UUID documentId = medicalDocumentService
                .storeMedicalDocument(patientId, file, hash);

        // 🔴 IMPORTANT: check if embeddings already exist
        boolean alreadyIndexed =
                embeddingService.embeddingsExistForDocument(documentId);

        if (alreadyIndexed) {
            return ResponseEntity.ok("Document already indexed");
        }

        List<String> chunks = chunker.chunk(text, 500);
        for (String chunk : chunks) {
            embeddingService.storeEmbedding(documentId, chunk);
        }

        return ResponseEntity.ok("Uploaded and indexed");
    }

}

