package com.dhriti.infotech.controller;

import com.dhriti.infotech.service.DocumentParserService;
import com.dhriti.infotech.service.EmbeddingService;
import com.dhriti.infotech.utils.TextChunker;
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

    public DocumentController(DocumentParserService parser, TextChunker chunker, EmbeddingService embeddingService) {
        this.parser = parser;
        this.chunker = chunker;
        this.embeddingService = embeddingService;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> upload(
            @RequestParam UUID patientId,
            @RequestParam MultipartFile file) {

        String text = parser.extractText(file);

        UUID docId = UUID.randomUUID();

        List<String> chunks = chunker.chunk(text, 500);
        chunks.forEach(chunk ->
                embeddingService.storeEmbedding(docId, chunk));

        return ResponseEntity.ok("Uploaded and indexed");
    }
}

