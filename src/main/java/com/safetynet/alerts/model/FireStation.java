package com.safetynet.alerts.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FireStation {
    @NotBlank private String address;
    @NotBlank private String station;

    public FireStation(String address, String station) {
        this.address = address;
        this.station = station;
    }

    public String generateKey() {
        return "fireStation_" + address.toLowerCase() + "_" + station.toLowerCase();
    }

    public static String buildKey(String address, String station) {
        return "fireStation_" + address.toLowerCase() + "_" + station.toLowerCase();
    }
}
