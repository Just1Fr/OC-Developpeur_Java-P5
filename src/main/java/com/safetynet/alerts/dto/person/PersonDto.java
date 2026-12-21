package com.safetynet.alerts.dto.person;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Builder
@AllArgsConstructor
@Getter
@JsonInclude(Include.NON_NULL)
public class PersonDto {
    @NotBlank private final String firstName;
    @NotBlank private final String lastName;
    private final String address;
    private final String city;
    private final String zip;
    private final String phone;
    @Email private final String email;

    public String buildKey() {
        return "person_" + firstName.toLowerCase() + "_" + lastName.toLowerCase();
    }
}