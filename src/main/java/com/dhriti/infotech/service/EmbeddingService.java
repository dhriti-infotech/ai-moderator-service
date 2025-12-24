package com.dhriti.infotech.service;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class EmbeddingService {

    private final JdbcTemplate jdbcTemplate;
    private final EmbeddingModel embeddingModel;

    public EmbeddingService(
            JdbcTemplate jdbcTemplate,
            @Qualifier("openAiEmbeddingModel") EmbeddingModel embeddingModel
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.embeddingModel = embeddingModel;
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
        StringBuilder sb = new StringBuilder();
        sb.append('{');

        for (int i = 0; i < vector.length; i++) {
            sb.append(vector[i]);
            if (i < vector.length - 1) {
                sb.append(',');
            }
        }

        sb.append('}');
        return sb.toString();
    }
}
