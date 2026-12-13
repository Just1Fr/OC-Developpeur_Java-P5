package com.safetynet.alerts.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Person {
    @NotBlank private final String firstName;
    @NotBlank private final String lastName;
    @NotBlank private String address;
    @NotBlank private String city;
    @NotBlank private String zip;
    @NotBlank private String phone;
    @NotBlank @Email private String email;

    public String generateKey() {
        return "person_" + firstName.toLowerCase() + "_" + lastName.toLowerCase();
    }

    public static String buildKey(String firstName, String lastName) {
        return "person_" + firstName.toLowerCase() + "_" + lastName.toLowerCase();
    }
}
