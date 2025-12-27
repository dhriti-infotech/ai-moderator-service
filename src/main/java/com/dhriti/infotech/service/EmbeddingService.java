package com.dhriti.infotech.service;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.UUID;

@Service
public class EmbeddingService {

    private final JdbcTemplate jdbcTemplate;
    private final EmbeddingModel embeddingModel;

    public EmbeddingService(
            JdbcTemplate jdbcTemplate,
            EmbeddingModel embeddingModel
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.embeddingModel = embeddingModel;
    }


    public boolean embeddingsExistForDocument(UUID documentId) {
        Integer count = jdbcTemplate.queryForObject("""
        SELECT COUNT(*)
        FROM medical_embedding
        WHERE document_id = ?
    """, Integer.class, documentId);

        return count > 0;
    }

    public void storeEmbedding(UUID documentId, String content) {

        float[] vector = embeddingModel.embed(content);

        String pgVector = toPgVector(vector);

        jdbcTemplate.update("""
            INSERT INTO medical_embedding
            (id, document_id, content, embedding)
            VALUES (?, ?, ?, ?::vector)
        """,
                UUID.randomUUID(),
                documentId,
                content,
                pgVector);
    }

    // ✅ ONLY SAFE METHOD FOR float[]
    private String toPgVector(float[] vector) {
        // pgvector expects: [0.1, 0.2, ...]
        return Arrays.toString(vector);
    }
}
