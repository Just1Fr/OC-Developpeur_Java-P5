package com.safetynet.alerts.mapper;

import com.safetynet.alerts.dto.firestation.FireStationDto;
import com.safetynet.alerts.model.FireStation;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface FireStationMapper {
    FireStationDto toDto(FireStation fireStation);

    FireStation fromDto(FireStationDto fireStationDto);

    void updateFromDto(FireStationDto fireStationDto, @MappingTarget FireStation fireStation);
}
