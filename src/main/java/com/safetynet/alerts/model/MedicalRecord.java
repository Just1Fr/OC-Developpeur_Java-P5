package com.safetynet.alerts.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class MedicalRecord {
    @NotBlank private String firstName;
    @NotBlank private String lastName;
    @JsonFormat(pattern = "MM/dd/yyyy")
    @NotNull private LocalDate birthDate;
    private List<String> medications;
    private List<String> allergies;

    public String generateKey() {
        return "medicalRecord_" + firstName.toLowerCase() + "_" + lastName.toLowerCase();
    }

    public static String buildKey(String firstName, String lastName) {
        return "medicalRecord_" + firstName.toLowerCase() + "_" + lastName.toLowerCase();
    }
}
