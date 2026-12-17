package com.safetynet.alerts.dto.person;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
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
@JsonInclude(Include.NON_NULL)
public class ChildInfoDto {
    @NotBlank private final String firstName;
    @NotBlank private final String lastName;
    private final Integer age;
    @Valid @NotNull final Set<HomeMemberDto> homeMembers;
}