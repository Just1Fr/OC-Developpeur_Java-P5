package com.safetynet.alerts.dto.firestation;

import com.safetynet.alerts.dto.person.PersonsAtAddressDto;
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
public class PersonsAtAddressByStationDto {
    @NotBlank private final String station;
    @Valid @NotNull private final Set<PersonsAtAddressDto> personsAtAddress;
}