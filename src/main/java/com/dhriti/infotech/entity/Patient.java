package com.dhriti.infotech.entity;

import com.dhriti.infotech.dto.PatientDTO;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "patient")
public class Patient {

    @Id
    private UUID id;

    private String patientCode;
    private String name;
    private LocalDate dob;
    private String gender;
    private String govtIdType;
    private String govtIdNbr;
    private String contactInfo;
    private String address;
//    private LocalDateTime createdAt;

    public Patient(PatientDTO patientDto) {
        this.name = patientDto.getName();
        this.dob = patientDto.getDob();
        this.gender = patientDto.getGender();
        this.govtIdType = patientDto.getGovtIdType();
        this.govtIdNbr = patientDto.getGovtIdNbr();
        this.contactInfo = patientDto.getContactInfo();
        this.address = patientDto.getAddress();
    }
}
