package com.safetynet.alerts.controller;

import com.safetynet.alerts.dto.person.ChildInfoDto;
import com.safetynet.alerts.dto.person.PersonDto;
import com.safetynet.alerts.dto.person.PersonInfoDto;
import com.safetynet.alerts.dto.person.PersonsAndStationsDto;
import com.safetynet.alerts.model.Person;
import com.safetynet.alerts.service.PersonService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/person")
@AllArgsConstructor
public class PersonController {
    private final PersonService personService;

    @GetMapping
    public ResponseEntity<Set<PersonDto>> getAll() {
        return ResponseEntity.ok(personService.findAll());
    }

    @PostMapping
    public ResponseEntity<PersonDto> add(@Valid @RequestBody Person person) {
        Optional<PersonDto> saved = personService.add(person);
        return saved.isPresent()
                ? ResponseEntity.ok(saved.get())
                : ResponseEntity.badRequest().build();
    }

    @PutMapping
    public ResponseEntity<PersonDto> update(@Valid @RequestBody PersonDto personDto) {
        Optional<PersonDto> updated = personService.update(personDto);
        return updated.isPresent()
                ? ResponseEntity.ok(updated.get())
                : ResponseEntity.notFound().build();
    }

    @DeleteMapping(params = {"firstName", "lastName"})
    public ResponseEntity<Void> delete(@RequestParam String firstName, @RequestParam String lastName) {
        Boolean deleted = personService.remove(firstName, lastName);
        return deleted
                ? ResponseEntity.ok().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping(value = "/personInfoLastName", params = "lastName")
    public ResponseEntity<Set<PersonInfoDto>> getPersonsByLastName(@RequestParam String lastName) {
        Optional<Set<PersonInfoDto>> personsInfoSet = personService.getPersonsByLastName(lastName);
        return personsInfoSet.isPresent()
                ? ResponseEntity.ok(personsInfoSet.get())
                : ResponseEntity.notFound().build();
    }

    @GetMapping(value = "/childAlert", params = "address")
    public ResponseEntity<Set<ChildInfoDto>> getChildrenByAddress(@RequestParam String address) {
        Optional<Set<ChildInfoDto>> childInfoSet = personService.getChildrenByAddress(address);
        return childInfoSet.isPresent()
                ? ResponseEntity.ok(childInfoSet.get())
                : ResponseEntity.notFound().build();
    }

    @GetMapping(value = "/fire", params = "address")
    public ResponseEntity<PersonsAndStationsDto> getPersonsAndStationsByAddress(@RequestParam String address) {
        Optional<PersonsAndStationsDto> personsAndStations = personService.getPersonsAndStationsByAddress(address);
        return personsAndStations.isPresent()
                ? ResponseEntity.ok(personsAndStations.get())
                : ResponseEntity.notFound().build();
    }

    @GetMapping(value = "/communityEmail", params = "city")
    public ResponseEntity<Set<String>> getEmailsByCity(@RequestParam String city) {
        Optional<Set<String>> emailSet = personService.getEmailsByCity(city);
        return emailSet.isPresent()
                ? ResponseEntity.ok(emailSet.get())
                : ResponseEntity.notFound().build();
    }
}
