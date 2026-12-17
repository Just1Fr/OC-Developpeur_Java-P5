package com.safetynet.alerts.dto.firestation;

import com.safetynet.alerts.dto.person.PersonInfoDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.Set;


@Builder
@AllArgsConstructor
@Getter
public class PersonsByStationDto {
    @Min(0) private final int adults;
    @Min(0) private final int children;
    @Valid @NotNull private final Set<PersonInfoDto> persons;
}