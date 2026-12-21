package com.safetynet.alerts.dto.medicalrecord;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

@Builder
@AllArgsConstructor
@Getter
@JsonInclude(Include.NON_NULL)
public class MedicalRecordDto {
    @NotBlank private final String firstName;
    @NotBlank private final String lastName;
    @JsonFormat(pattern = "MM/dd/yyyy")
    private final LocalDate birthDate;
    private final List<String> medications;
    private final List<String> allergies;

    public String buildKey() {
        return "medicalRecord_" + firstName.toLowerCase() + "_" + lastName.toLowerCase();
    }
}
