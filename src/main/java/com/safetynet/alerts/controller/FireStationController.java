package com.safetynet.alerts.controller;

import com.safetynet.alerts.dto.firestation.FireStationDto;
import com.safetynet.alerts.dto.firestation.PersonsAtAddressByStationDto;
import com.safetynet.alerts.dto.firestation.PersonsByStationDto;
import com.safetynet.alerts.model.FireStation;
import com.safetynet.alerts.service.FireStationService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/fireStation")
@AllArgsConstructor
public class FireStationController {
    private final FireStationService fireStationService;

    @GetMapping
    public ResponseEntity<Set<FireStationDto>> getAll() {
        return ResponseEntity.ok(fireStationService.findAll());
    }

    @PostMapping
    public ResponseEntity<FireStationDto> add(@Valid @RequestBody FireStation fireStation) {
        Optional<FireStationDto> saved = fireStationService.add(fireStation);
        return saved.isPresent()
                ? ResponseEntity.ok(saved.get())
                : ResponseEntity.badRequest().build();
    }

    @PutMapping(params = { "address", "station", "newStation" })
    public ResponseEntity<FireStationDto> update(@RequestParam String address, @RequestParam String station, @RequestParam String newStation) {
        Optional<FireStationDto> updated = fireStationService.update(address, station, newStation);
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
    public ResponseEntity<PersonsByStationDto> getPersonsByStation(@RequestParam String station) {
        Optional<PersonsByStationDto> personsByStation = fireStationService.getPersonsByStation(station);
        return personsByStation.isPresent()
                ? ResponseEntity.ok(personsByStation.get())
                : ResponseEntity.notFound().build();
    }

    @GetMapping(value = "/phoneAlert", params = "station")
    public ResponseEntity<Set<String>> getPhonesByStation(@RequestParam String station) {
        Optional<Set<String>> phoneSet = fireStationService.getPhonesByStation(station);
        return phoneSet.isPresent()
                ? ResponseEntity.ok(phoneSet.get())
                : ResponseEntity.notFound().build();
    }

    @GetMapping(value = "/flood", params = "stations")
    public ResponseEntity<Set<PersonsAtAddressByStationDto>> getPersonsAtAddressByStations(@RequestParam List<String> stations) {
        Optional<Set<PersonsAtAddressByStationDto>> personsAtAddressByStationSet = fireStationService.getPersonsAtAddressByStations(stations);
        return personsAtAddressByStationSet.isPresent()
                ? ResponseEntity.ok(personsAtAddressByStationSet.get())
                : ResponseEntity.notFound().build();
    }
}
