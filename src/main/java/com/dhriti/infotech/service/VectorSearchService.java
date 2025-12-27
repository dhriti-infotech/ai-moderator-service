package com.dhriti.infotech.service;

import com.dhriti.infotech.repository.PatientRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
//
//@Service
//public class VectorSearchService {
//
//    private final JdbcTemplate jdbcTemplate;
//    private final EmbeddingModel embeddingModel;
//
//    public VectorSearchService(
//            JdbcTemplate jdbcTemplate, EmbeddingModel embeddingModel
//    ) {
//        this.jdbcTemplate = jdbcTemplate;
//        this.embeddingModel = embeddingModel;
//    }
//
//    public List<String> search(String query) {
//
//        float[] vector = embeddingModel.embed(query);
//
//        String pgVector = toPgVector(vector);
//
//        return jdbcTemplate.queryForList("""
//        SELECT content
//        FROM medical_embedding
//        ORDER BY embedding <-> ?::vector
//        LIMIT 5
//    """, String.class, pgVector);
//    }
//    private String toPgVector(float[] vector) {
//        return java.util.stream.IntStream
//                .range(0, vector.length)
//                .mapToObj(i -> Float.toString(vector[i]))
//                .collect(java.util.stream.Collectors.joining(", ", "[", "]"));
//    }
//
//}

@Service
public class VectorSearchService {

    private final JdbcTemplate jdbcTemplate;
    private final EmbeddingModel embeddingModel;

    public VectorSearchService(
            JdbcTemplate jdbcTemplate,
            EmbeddingModel embeddingModel
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.embeddingModel = embeddingModel;
    }

        public List<String> search(String query) {

        float[] vector = embeddingModel.embed(query);

        String pgVector = toPgVector(vector);

        return jdbcTemplate.queryForList("""
        SELECT content
        FROM medical_embedding
        ORDER BY embedding <-> ?::vector
        LIMIT 5
    """, String.class, pgVector);
    }

    public List<String> search(UUID patientId, String query) {

        float[] vector = embeddingModel.embed(query);
        String pgVector = toPgVector(vector);

        return jdbcTemplate.queryForList("""
            SELECT me.content
            FROM medical_embedding me
            JOIN medical_document md
              ON me.document_id = md.id
            WHERE md.patient_id = ?
            ORDER BY me.embedding <-> ?::vector
            LIMIT 5
        """, String.class, patientId, pgVector);
    }

    private String toPgVector(float[] vector) {
        return java.util.stream.IntStream
                .range(0, vector.length)
                .mapToObj(i -> Float.toString(vector[i]))
                .collect(java.util.stream.Collectors.joining(", ", "[", "]"));
    }
}

