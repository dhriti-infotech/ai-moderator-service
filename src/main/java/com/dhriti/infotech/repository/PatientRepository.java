package com.dhriti.infotech.repository;

import com.dhriti.infotech.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PatientRepository extends JpaRepository<Patient, UUID> {

    /**
     * Find patient by human-readable patient code.
     * Used by patient-aware /ask API.
     */
    Optional<Patient> findByPatientCode(String patientCode);
}

