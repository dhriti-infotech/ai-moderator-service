package com.dhriti.infotech.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PatientDTO {
    private String name;
    private LocalDate dob;
    private String gender;
    private String govtIdType;
    private String govtIdNbr;
    private String contactInfo;
    private String address;
}

