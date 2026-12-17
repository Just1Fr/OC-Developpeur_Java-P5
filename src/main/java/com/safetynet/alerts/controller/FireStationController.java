package com.safetynet.alerts.controller;

import com.safetynet.alerts.model.FireStation;
import com.safetynet.alerts.service.FireStationService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/fireStation")
@AllArgsConstructor
public class FireStationController {
    private final FireStationService fireStationService;

    @GetMapping
    public ResponseEntity<List<FireStation>> getAll() {
        return ResponseEntity.ok(fireStationService.findAll());
    }

    @PostMapping
    public ResponseEntity<FireStation> add(@Valid @RequestBody FireStation fireStation) {
        Optional<FireStation> saved = fireStationService.add(fireStation);
        return saved.isPresent()
                ? ResponseEntity.ok(saved.get())
                : ResponseEntity.badRequest().build();
    }

    @PutMapping(params = { "address", "station", "newStation" })
    public ResponseEntity<FireStation> update(@RequestParam String address, @RequestParam String station, @RequestParam String newStation) {
        Optional<FireStation> updated = fireStationService.update(address, station, newStation);
        return updated.isPresent()
                ? ResponseEntity.ok(updated.get())
                : ResponseEntity.notFound().build();
    }

    @DeleteMapping(params = { "address", "station" })
    public ResponseEntity<Void> delete(@RequestParam String address, @RequestParam String station) {
        Boolean deleted = fireStationService.remove(address, station);
        return deleted
                ? ResponseEntity.ok().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping(value = "/fireStationNumber", params = "station")
    public ResponseEntity<Map<String, Object>> getPersonByFireStationNumber(@RequestParam String station) {
        Optional<Map<String, Object>> personInfoSet = fireStationService.getPersonByFireStationNumber(station);
        return personInfoSet.isPresent()
                ? ResponseEntity.ok(personInfoSet.get())
                : ResponseEntity.notFound().build();
    }

    @GetMapping(value = "/phoneAlert", params = "station")
    public ResponseEntity<Set<String>> getPhoneByStation(@RequestParam String station) {
        Optional<Set<String>> phoneSet = fireStationService.getPhoneByStation(station);
        return phoneSet.isPresent()
                ? ResponseEntity.ok(phoneSet.get())
                : ResponseEntity.notFound().build();
    }

    @GetMapping(value = "/flood", params = "stations")
    public ResponseEntity<Set<Map<String, Object>>> getPersonByAddressByStations(@RequestParam List<String> stations) {
        Optional<Set<Map<String, Object>>> personByAddressByStationSet = fireStationService.getPersonByAddressByStations(stations);
        return personByAddressByStationSet.isPresent()
                ? ResponseEntity.ok(personByAddressByStationSet.get())
                : ResponseEntity.notFound().build();
    }
}
