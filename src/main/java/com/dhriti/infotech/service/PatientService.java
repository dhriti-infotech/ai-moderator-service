package com.dhriti.infotech.service;

import com.dhriti.infotech.dto.PatientDTO;
import com.dhriti.infotech.entity.Patient;
import com.dhriti.infotech.utils.PatientCodeGenerator;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import com.dhriti.infotech.repository.PatientRepository;

import java.util.UUID;

@Service
public class PatientService {

    @Autowired
    private PatientRepository patientRepository;

    @Transactional
    public Patient onboardPatient(Patient patient) {
        return patientRepository.save(patient);
    }
}
