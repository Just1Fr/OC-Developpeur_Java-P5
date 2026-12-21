package com.safetynet.alerts.dto.firestation;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Builder
@AllArgsConstructor
@Getter
public class FireStationDto {
    @NotBlank private final String address;
    @NotBlank private final String station;

    public String buildKey() {
        return "fireStation_" + address.toLowerCase() + "_" + station.toLowerCase();
    }
}
