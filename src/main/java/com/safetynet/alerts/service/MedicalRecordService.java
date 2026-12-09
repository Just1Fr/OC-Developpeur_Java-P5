package com.safetynet.alerts.service;

import com.safetynet.alerts.model.MedicalRecord;
import com.safetynet.alerts.repository.MedicalRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MedicalRecordService {
    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

    public List<MedicalRecord> findAll() {
        return medicalRecordRepository.findAll();
    }

    public Optional<MedicalRecord> add(MedicalRecord medicalRecord) {
        if (medicalRecordRepository.findByFirstNameAndLastName(medicalRecord.getFirstName(), medicalRecord.getLastName()).isEmpty()) {
            return Optional.ofNullable(medicalRecordRepository.save(medicalRecord));
        } else {
            return Optional.empty();
        }
    }

    public Optional<MedicalRecord> update(MedicalRecord medicalRecord) {
        if (medicalRecordRepository.findByFirstNameAndLastName(medicalRecord.getFirstName(), medicalRecord.getLastName()).isPresent()) {
            return Optional.ofNullable(medicalRecordRepository.save(medicalRecord));
        } else {
            return Optional.empty();
        }
    }

    public Boolean remove(String firstName, String lastName) {
        return medicalRecordRepository.deleteByFirstNameAndLastName(firstName, lastName);
    }
}
