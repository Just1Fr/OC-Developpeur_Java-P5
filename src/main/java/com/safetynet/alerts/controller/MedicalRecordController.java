package com.safetynet.alerts.controller;

import com.safetynet.alerts.dto.medicalrecord.MedicalRecordDto;
import com.safetynet.alerts.model.MedicalRecord;
import com.safetynet.alerts.service.MedicalRecordService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.Set;

@Slf4j
@RestController
@RequestMapping("/medicalRecord")
@AllArgsConstructor
public class MedicalRecordController {
    private final MedicalRecordService medicalRecordService;

    @GetMapping
    public ResponseEntity<Set<MedicalRecordDto>> getAll() {
        log.debug("GET /medicalRecord");
        Set<MedicalRecordDto> medicalRecords = medicalRecordService.findAll();

        if (medicalRecords != null) {
            log.info("Returned {} medical records", medicalRecords.size());
            return ResponseEntity.ok(medicalRecords);
        } else {
            log.error("Failed to get all medical records");
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping
    public ResponseEntity<MedicalRecordDto> add(@Valid @RequestBody MedicalRecord medicalRecord) {
        log.debug("POST /medicalRecord ({})", medicalRecord.buildKey());
        Optional<MedicalRecordDto> saved = medicalRecordService.add(medicalRecord);
        String key = saved.isPresent() ? saved.get().buildKey() : medicalRecord.buildKey();

        if (saved.isPresent()) {
            log.info("Added {}", key);
            return ResponseEntity.ok(saved.get());
        } else {
            log.error("Failed to add {}", key);
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping
    public ResponseEntity<MedicalRecordDto> update(@Valid @RequestBody MedicalRecordDto medicalRecordDto) {
        log.debug("PUT /medicalRecord ({})", medicalRecordDto.buildKey());
        Optional<MedicalRecordDto> updated = medicalRecordService.update(medicalRecordDto);
        String key = updated.isPresent() ? updated.get().buildKey() : medicalRecordDto.buildKey();

        if (updated.isPresent()) {
            log.info("Updated {}", key);
            return ResponseEntity.ok(updated.get());
        } else {
            log.error("Failed to update {}", key);
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping(params = { "firstName", "lastName" })
    public ResponseEntity<Void> delete(@RequestParam String firstName, @RequestParam String lastName) {
        log.debug("DELETE /medicalRecord?firstName={}&lastName={}", firstName, lastName);
        Boolean deleted = medicalRecordService.remove(firstName, lastName);
        String key = MedicalRecord.buildKey(firstName, lastName);

        if (deleted) {
            log.info("Deleted {}", key);
            return ResponseEntity.ok().build();
        } else {
            log.error("Failed to delete {}", key);
            return ResponseEntity.notFound().build();
        }
    }
}
