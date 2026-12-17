package com.safetynet.alerts.mapper;

import com.safetynet.alerts.dto.medicalrecord.MedicalRecordDto;
import com.safetynet.alerts.model.MedicalRecord;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface MedicalRecordMapper {
    MedicalRecordDto toDto(MedicalRecord medicalRecord);

    MedicalRecord fromDto(MedicalRecordDto medicalRecordDto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateFromDto(MedicalRecordDto medicalRecordDto, @MappingTarget MedicalRecord medicalRecord);
}
