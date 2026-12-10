package com.safetynet.alerts.controller;

import com.safetynet.alerts.model.MedicalRecord;
import com.safetynet.alerts.service.MedicalRecordService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/medicalRecord")
public class MedicalRecordController {
    @Autowired
    private MedicalRecordService medicalRecordService;

    @GetMapping
    public ResponseEntity<List<MedicalRecord>> getAll() {
        return ResponseEntity.ok(medicalRecordService.findAll());
    }

    @PostMapping
    public ResponseEntity<MedicalRecord> add(@Valid @RequestBody MedicalRecord medicalRecord) {
        Optional<MedicalRecord> saved = medicalRecordService.add(medicalRecord);
        return saved.isPresent()
                ? ResponseEntity.ok(saved.get())
                : ResponseEntity.badRequest().build();
    }

    @PutMapping
    public ResponseEntity<MedicalRecord> update(@Valid @RequestBody MedicalRecord medicalRecord) {
        Optional<MedicalRecord> updated = medicalRecordService.update(medicalRecord);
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
