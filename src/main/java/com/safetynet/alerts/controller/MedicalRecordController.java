package com.safetynet.alerts.controller;

import com.safetynet.alerts.dto.medicalrecord.MedicalRecordDto;
import com.safetynet.alerts.model.MedicalRecord;
import com.safetynet.alerts.service.MedicalRecordService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/medicalRecord")
@AllArgsConstructor
public class MedicalRecordController {
    private final MedicalRecordService medicalRecordService;

    @GetMapping
    public ResponseEntity<Set<MedicalRecordDto>> getAll() {
        return ResponseEntity.ok(medicalRecordService.findAll());
    }

    @PostMapping
    public ResponseEntity<MedicalRecordDto> add(@Valid @RequestBody MedicalRecord medicalRecord) {
        Optional<MedicalRecordDto> saved = medicalRecordService.add(medicalRecord);
        return saved.isPresent()
                ? ResponseEntity.ok(saved.get())
                : ResponseEntity.badRequest().build();
    }

    @PutMapping
    public ResponseEntity<MedicalRecordDto> update(@Valid @RequestBody MedicalRecordDto medicalRecordDto) {
        Optional<MedicalRecordDto> updated = medicalRecordService.update(medicalRecordDto);
        return updated.isPresent()
                ? ResponseEntity.ok(updated.get())
                : ResponseEntity.notFound().build();
    }

    @DeleteMapping(params = { "firstName", "lastName" })
    public ResponseEntity<Void> delete(@RequestParam String firstName, @RequestParam String lastName) {
        Boolean deleted = medicalRecordService.remove(firstName, lastName);
        return deleted
                ? ResponseEntity.ok().build()
                : ResponseEntity.notFound().build();
    }
}
