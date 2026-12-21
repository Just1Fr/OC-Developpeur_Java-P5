package com.safetynet.alerts.repository.json;

import com.safetynet.alerts.model.MedicalRecord;
import com.safetynet.alerts.repository.MedicalRecordRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Repository
@AllArgsConstructor
public class JsonMedicalRecordRepository implements MedicalRecordRepository {
    private final JsonDataStore dataStore;

    @Override
    public List<MedicalRecord> findAll() {
        return dataStore.getAllMedicalRecords();
    }

    @Override
    public Optional<MedicalRecord> findByFirstNameAndLastName(String firstName, String lastName) {
        return Optional.ofNullable(dataStore.getMedicalRecord(MedicalRecord.buildKey(firstName, lastName)));
    }

    @Override
    public List<MedicalRecord> findByLastName(String lastName) {
        return findAll().stream()
                .filter(medicalRecord -> medicalRecord.getLastName().equalsIgnoreCase(lastName))
                .toList();
    }

    @Override
    public MedicalRecord save(MedicalRecord medicalRecord) {
        if (medicalRecord == null || medicalRecord.getFirstName().isEmpty() || medicalRecord.getLastName().isEmpty()) {
            log.error("Can't add invalid or existing medical record");
            return null;
        }
        dataStore.saveMedicalRecord(medicalRecord.buildKey(), medicalRecord);
        return medicalRecord;
    }

    @Override
    public MedicalRecord update(MedicalRecord medicalRecord) {
        if (medicalRecord == null || findByFirstNameAndLastName(medicalRecord.getFirstName(), medicalRecord.getLastName()).isEmpty()) {
            log.error("Can't update non-existing or invalid medical record");
            return null;
        }
        dataStore.saveMedicalRecord(medicalRecord.buildKey(), medicalRecord);
        return medicalRecord;
    }

    @Override
    public boolean deleteByFirstNameAndLastName(String firstName, String lastName) {
        return dataStore.deleteMedicalRecord(MedicalRecord.buildKey(firstName, lastName));
    }
}
