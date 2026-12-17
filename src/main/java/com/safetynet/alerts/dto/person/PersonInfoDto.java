package com.safetynet.alerts.dto.person;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import jakarta.validation.constraints.Email;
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
public class PersonInfoDto {
    @NotBlank private final String firstName;
    @NotBlank private final String lastName;
    private final String address;
    private final String city;
    private final String zip;
    private final String phone;
    @Email private final String email;
    private final Integer age;
    @JsonFormat(pattern = "MM/dd/yyyy")
    private final LocalDate birthDate;
    private final List<String> medications;
    private final List<String> allergies;
}