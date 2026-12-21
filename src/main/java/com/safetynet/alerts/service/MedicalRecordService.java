package com.safetynet.alerts.service;

import com.safetynet.alerts.dto.medicalrecord.MedicalRecordDto;
import com.safetynet.alerts.mapper.MedicalRecordMapper;
import com.safetynet.alerts.model.MedicalRecord;
import com.safetynet.alerts.repository.MedicalRecordRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@AllArgsConstructor
public class MedicalRecordService {
    private final MedicalRecordRepository medicalRecordRepository;
    private final MedicalRecordMapper medicalRecordMapper;

    public Set<MedicalRecordDto> findAll() {
        List<MedicalRecord> medicalRecords = medicalRecordRepository.findAll();
        Set<MedicalRecordDto> medicalRecordDtos = new HashSet<>();
        medicalRecords.forEach(record -> medicalRecordDtos.add(medicalRecordMapper.toDto(record)));

        return medicalRecordDtos;
    }

    public Optional<MedicalRecordDto> add(MedicalRecord medicalRecord) {
        Optional<MedicalRecord> existingMedicalRecord = medicalRecordRepository
                .findByFirstNameAndLastName(medicalRecord.getFirstName(), medicalRecord.getLastName());

        if (existingMedicalRecord.isEmpty()) {
            return Optional.ofNullable(medicalRecordMapper.toDto(
                    medicalRecordRepository.save(medicalRecord)
            ));
        } else {
            return Optional.empty();
        }
    }

    public Optional<MedicalRecordDto> update(MedicalRecordDto medicalRecordDto) {
        Optional<MedicalRecord> existingMedicalRecord = medicalRecordRepository
                .findByFirstNameAndLastName(medicalRecordDto.getFirstName(), medicalRecordDto.getLastName());

        if (existingMedicalRecord.isPresent()) {
            medicalRecordMapper.updateFromDto(medicalRecordDto, existingMedicalRecord.get());
            return Optional.ofNullable(medicalRecordMapper.toDto(
                    medicalRecordRepository.update(existingMedicalRecord.get())
            ));
        } else {
            return Optional.empty();
        }
    }

    public Boolean remove(String firstName, String lastName) {
        return medicalRecordRepository.deleteByFirstNameAndLastName(firstName, lastName);
    }
}
