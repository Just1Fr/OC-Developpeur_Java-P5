package com.safetynet.alerts.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
public class MedicalRecord {
    @NotBlank private final String firstName;
    @NotBlank private final String lastName;
    @JsonFormat(pattern = "MM/dd/yyyy")
    @NotNull private LocalDate birthDate;
    @NotNull private List<String> medications;
    @NotNull private List<String> allergies;

    public String generateKey() {
        return "medicalRecord_" + firstName.toLowerCase() + "_" + lastName.toLowerCase();
    }

    public static String buildKey(String firstName, String lastName) {
        return "medicalRecord_" + firstName.toLowerCase() + "_" + lastName.toLowerCase();
    }
}
