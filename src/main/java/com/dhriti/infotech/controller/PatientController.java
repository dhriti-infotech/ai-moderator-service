package com.dhriti.infotech.controller;

import com.dhriti.infotech.entity.Patient;
import com.dhriti.infotech.service.PatientService;
import com.dhriti.infotech.utils.PatientCodeGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.dhriti.infotech.dto.PatientDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.UUID;


@RestController
@RequestMapping("/patients")
public class PatientController {

    @Autowired
    private PatientService patientService;

    @PostMapping("/onboard")
    public ResponseEntity<?> onboardPatient(@RequestBody PatientDTO patientDto) {
        try {
            // Map PatientDTO to Patient entity
            Patient patientEntity = new Patient(patientDto);
            patientEntity.setId(UUID.randomUUID());
            patientEntity.setPatientCode(PatientCodeGenerator
                    .generate(
                            patientEntity.getName(),
                            patientEntity.getDob(),
                            patientEntity.getGovtIdNbr())
            );
            Patient onboardedPatient = patientService.onboardPatient(patientEntity);
            return ResponseEntity.ok(onboardedPatient);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error onboarding patient: " + e.getMessage());
        }
    }
}
