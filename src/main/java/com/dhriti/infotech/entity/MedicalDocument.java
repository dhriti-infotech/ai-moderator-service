package com.dhriti.infotech.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "medical_document")
public class MedicalDocument {

    @Id
    private UUID id;

    private UUID patientId;
    private String type;
    private String sourceName;
    private LocalDateTime createdAt;
}

