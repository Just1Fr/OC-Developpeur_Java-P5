package com.safetynet.alerts.dto.person;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;


@Builder
@AllArgsConstructor
@Getter
@JsonInclude(Include.NON_NULL)
public class HomeMemberDto {
    @NotBlank private final String firstName;
    @NotBlank private final String lastName;
    private final Integer age;
}