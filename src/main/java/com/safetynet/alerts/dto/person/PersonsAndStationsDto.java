package com.safetynet.alerts.dto.person;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.Set;


@Builder
@AllArgsConstructor
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PersonsAndStationsDto {
    @NotNull private final Set<String> stations;
    @Valid @NotNull private final Set<PersonInfoDto> persons;
}