package com.dhriti.infotech.service;

import com.dhriti.infotech.entity.MedicalDocument;
import lombok.AllArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;
@Service
public class MedicalDocumentService {

    private final JdbcTemplate jdbcTemplate;

    public MedicalDocumentService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public UUID storeMedicalDocument(
            UUID patientId,
            MultipartFile file,
            String contentHash
    ) {
        try {
            UUID documentId = UUID.randomUUID();

            jdbcTemplate.update("""
                INSERT INTO medical_document
                (id, patient_id, type, source_name, content_hash)
                VALUES (?, ?, ?, ?, ?)
            """,
                    documentId,
                    patientId,
                    "NOTE",
                    file.getOriginalFilename(),
                    contentHash
            );

            return documentId; // ✅ new document

        } catch (DuplicateKeyException e) {

            // ✅ Document already exists → fetch existing ID
            return jdbcTemplate.queryForObject("""
                SELECT id
                FROM medical_document
                WHERE patient_id = ? AND content_hash = ?
            """, UUID.class, patientId, contentHash);
        }
    }
}
