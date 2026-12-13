package com.safetynet.alerts.model;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FireStation {
    @NotBlank private String address;
    @NotBlank private String station;

    public String generateKey() {
        return "fireStation_" + address.toLowerCase() + "_" + station.toLowerCase();
    }

    public static String buildKey(String address, String station) {
        return "fireStation_" + address.toLowerCase() + "_" + station.toLowerCase();
    }
}
