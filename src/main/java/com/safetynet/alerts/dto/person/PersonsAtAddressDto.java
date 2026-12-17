package com.safetynet.alerts.dto.person;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.Set;

@Builder
@AllArgsConstructor
@Getter
public class PersonsAtAddressDto {
    @NotBlank private final String address;
    @Valid @NotNull private final Set<PersonInfoDto> persons;
}