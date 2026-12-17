package com.safetynet.alerts.repository;

import com.safetynet.alerts.model.MedicalRecord;

import java.util.List;
import java.util.Optional;

public interface MedicalRecordRepository {
    List<MedicalRecord> findAll();

    Optional<MedicalRecord> findByFirstNameAndLastName(String firstName, String lastName);

    List<MedicalRecord> findByLastName(String lastName);

    MedicalRecord save(MedicalRecord medicalRecord);

    MedicalRecord update(MedicalRecord medicalRecord);

    boolean deleteByFirstNameAndLastName(String firstName, String lastName);
}
