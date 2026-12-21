package com.safetynet.alerts.controller;

import com.safetynet.alerts.dto.firestation.FireStationDto;
import com.safetynet.alerts.dto.firestation.PersonsAtAddressByStationDto;
import com.safetynet.alerts.dto.firestation.PersonsByStationDto;
import com.safetynet.alerts.model.FireStation;
import com.safetynet.alerts.service.FireStationService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Slf4j
@RestController
@RequestMapping("/fireStation")
@AllArgsConstructor
public class FireStationController {

    private final FireStationService fireStationService;

    @GetMapping
    public ResponseEntity<Set<FireStationDto>> getAll() {
        log.info("GET /fireStation");
        Set<FireStationDto> fireStations = fireStationService.findAll();

        if (fireStations != null) {
            log.info("Returned {} fire stations", fireStations.size());
            return ResponseEntity.ok(fireStations);
        } else {
            log.error("Failed to get all fire stations");
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping
    public ResponseEntity<FireStationDto> add(@Valid @RequestBody FireStation fireStation) {
        log.debug("POST /fireStation ({})", fireStation.buildKey());
        Optional<FireStationDto> saved = fireStationService.add(fireStation);
        String key = saved.isPresent() ? saved.get().buildKey() : fireStation.buildKey();

        if (saved.isPresent()) {
            log.info("Added {}", key);
            return ResponseEntity.ok(saved.get());
        } else {
            log.error("Failed to add {}", key);
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping(params = { "address", "station", "newStation" })
    public ResponseEntity<FireStationDto> update(@RequestParam String address, @RequestParam String station, @RequestParam String newStation) {
        log.debug("PUT /fireStation?address={}&station={}&newStation={}", address, station, newStation);
        Optional<FireStationDto> updated = fireStationService.update(address, station, newStation);
        String keyPrev = FireStation.buildKey(address, station);
        String keyNew = FireStation.buildKey(address, newStation);

        if (updated.isPresent()) {
            log.info("Updated {} to {}", keyPrev, keyNew);
            return ResponseEntity.ok(updated.get());
        } else {
            log.error("Failed to update {} to {}", keyPrev, keyNew);
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping(params = { "address", "station" })
    public ResponseEntity<Void> delete(@RequestParam String address, @RequestParam String station) {
        log.debug("DELETE /fireStation?address={}&station={}", address, station);
        Boolean deleted = fireStationService.remove(address, station);
        String key = FireStation.buildKey(address, station);

        if (deleted) {
            log.info("Deleted {}", FireStation.buildKey(address, station));
            return ResponseEntity.ok().build();
        } else {
            log.error("Failed to delete {}", FireStation.buildKey(address, station));
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping(value = "/fireStationNumber", params = "station")
    public ResponseEntity<PersonsByStationDto> getPersonsByStation(@RequestParam String station) {
        log.debug("GET /fireStation/fireStationNumber?station={}", station);
        Optional<PersonsByStationDto> personsByStation = fireStationService.getPersonsByStation(station);

        if (personsByStation.isPresent()) {
            int adultsCount = personsByStation.get().getAdults();
            int childrenCount = personsByStation.get().getChildren();

            log.info("Returned {} adults and {} children for station {}", adultsCount, childrenCount, station);
            return ResponseEntity.ok(personsByStation.get());
        } else {
            log.error("Failed to get persons for station {}", station);
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping(value = "/phoneAlert", params = "station")
    public ResponseEntity<Set<String>> getPhonesByStation(@RequestParam String station) {
        log.debug("GET /fireStation/phoneAlert?station={}", station);
        Optional<Set<String>> phones = fireStationService.getPhonesByStation(station);

        if (phones.isPresent()) {
            int phonesCount = phones.get().size();

            log.info("Returned {} phones for station {}", phonesCount, station);
            return ResponseEntity.ok(phones.get());
        } else {
            log.error("Failed to get phones for station {}", station);
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping(value = "/flood", params = "stations")
    public ResponseEntity<Set<PersonsAtAddressByStationDto>> getPersonsAtAddressByStations(@RequestParam List<String> stations) {
        log.debug("GET /fireStation/flood?stations={}", stations);
        Optional<Set<PersonsAtAddressByStationDto>> personsAtAddressByStations = fireStationService.getPersonsAtAddressByStations(stations);

        if (personsAtAddressByStations.isPresent()) {
            int personsCount = personsAtAddressByStations.get().stream()
                    .flatMap(dto -> dto.getPersonsAtAddress().stream())
                    .mapToInt(personsAtAddress -> personsAtAddress.getPersons().size())
                    .sum();

            int addressesCount = personsAtAddressByStations.get().stream()
                    .mapToInt(dto -> dto.getPersonsAtAddress().size())
                    .sum();

            log.info("Returned {} persons and {} addresses for stations {}", personsCount, addressesCount, stations);
            return ResponseEntity.ok(personsAtAddressByStations.get());
        } else {
            log.error("Failed to get persons and addresses for stations {}", stations);
            return ResponseEntity.notFound().build();
        }
    }
}
