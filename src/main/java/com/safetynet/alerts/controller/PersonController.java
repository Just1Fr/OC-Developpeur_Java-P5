package com.safetynet.alerts.controller;

import com.safetynet.alerts.dto.person.ChildInfoDto;
import com.safetynet.alerts.dto.person.PersonDto;
import com.safetynet.alerts.dto.person.PersonInfoDto;
import com.safetynet.alerts.dto.person.PersonsAndStationsDto;
import com.safetynet.alerts.model.Person;
import com.safetynet.alerts.service.PersonService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.Set;

@Slf4j
@RestController
@RequestMapping("/person")
@AllArgsConstructor
public class PersonController {
    private final PersonService personService;

    @GetMapping
    public ResponseEntity<Set<PersonDto>> getAll() {
        log.debug("GET /person");
        Set<PersonDto> persons = personService.findAll();

        if (persons != null) {
            log.info("Returned {} persons", persons.size());
            return ResponseEntity.ok(persons);
        } else {
            log.error("Failed to get all persons");
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping
    public ResponseEntity<PersonDto> add(@Valid @RequestBody Person person) {
        log.debug("POST /person ({})", person.buildKey());
        Optional<PersonDto> saved = personService.add(person);
        String key = saved.isPresent() ? saved.get().buildKey() : person.buildKey();

        if (saved.isPresent()) {
            log.info("Added {}", key);
            return ResponseEntity.ok(saved.get());
        } else {
            log.error("Failed to add {}", key);
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping
    public ResponseEntity<PersonDto> update(@Valid @RequestBody PersonDto personDto) {
        log.debug("PUT /person ({})", personDto.buildKey());
        Optional<PersonDto> updated = personService.update(personDto);
        String key = updated.isPresent() ? updated.get().buildKey() : personDto.buildKey();

        if (updated.isPresent()) {
            log.info("Updated {}", key);
            return ResponseEntity.ok(updated.get());
        } else {
            log.error("Failed to update {}", key);
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping(params = {"firstName", "lastName"})
    public ResponseEntity<Void> delete(@RequestParam String firstName, @RequestParam String lastName) {
        log.debug("DELETE /person?firstName={}&lastName={}", firstName, lastName);
        Boolean deleted = personService.remove(firstName, lastName);
        String key = Person.buildKey(firstName, lastName);

        if (deleted) {
            log.info("Deleted {}", key);
            return ResponseEntity.ok().build();
        } else {
            log.error("Failed to delete {}", key);
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping(value = "/personInfoLastName", params = "lastName")
    public ResponseEntity<Set<PersonInfoDto>> getPersonsByLastName(@RequestParam String lastName) {
        log.debug("GET /person/personInfoLastName?lastName={}", lastName);
        Optional<Set<PersonInfoDto>> personsInfo = personService.getPersonsByLastName(lastName);

        if (personsInfo.isPresent()) {
            int personsCount = personsInfo.get().size();

            log.info("Returned {} persons with last name {}", personsCount, lastName);
            return ResponseEntity.ok(personsInfo.get());
        } else {
            log.error("Failed to get persons with last name {}", lastName);
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping(value = "/childAlert", params = "address")
    public ResponseEntity<Set<ChildInfoDto>> getChildrenByAddress(@RequestParam String address) {
        log.debug("GET /person/childAlert?address={}", address);
        Optional<Set<ChildInfoDto>> childrenInfo = personService.getChildrenByAddress(address);

        if (childrenInfo.isPresent()) {
            int childrenCount = childrenInfo.get().size();

            log.info("Returned {} children at address {}", childrenCount, address);
            return ResponseEntity.ok(childrenInfo.get());
        } else {
            log.error("Failed to get children at address {}", address);
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping(value = "/fire", params = "address")
    public ResponseEntity<PersonsAndStationsDto> getPersonsAndStationsByAddress(@RequestParam String address) {
        log.debug("GET /person/fire?address={}", address);
        Optional<PersonsAndStationsDto> personsAndStations = personService.getPersonsAndStationsByAddress(address);

        if (personsAndStations.isPresent()) {
            int personsCount = personsAndStations.get().getPersons().size();
            int stationsCount = personsAndStations.get().getStations().size();

            log.info("Returned {} persons and {} stations for address {}", personsCount, stationsCount, address);
            return ResponseEntity.ok(personsAndStations.get());
        } else {
            log.error("Failed to get persons and stations for address {}", address);
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping(value = "/communityEmail", params = "city")
    public ResponseEntity<Set<String>> getEmailsByCity(@RequestParam String city) {
        log.debug("GET /person/communityEmail?city={}", city);
        Optional<Set<String>> emails = personService.getEmailsByCity(city);

        if (emails.isPresent()) {
            int emailsCount = emails.get().size();

            log.info("Returned {} emails for city {}", emailsCount, city);
            return ResponseEntity.ok(emails.get());
        } else {
            log.error("Failed to get emails for city {}", city);
            return ResponseEntity.notFound().build();
        }
    }
}
