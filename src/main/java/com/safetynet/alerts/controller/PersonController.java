package com.safetynet.alerts.controller;

import com.safetynet.alerts.model.Person;
import com.safetynet.alerts.service.PersonService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/person")
@AllArgsConstructor
public class PersonController {
    private final PersonService personService;

    @GetMapping
    public ResponseEntity<List<Person>> getAll() {
        return ResponseEntity.ok(personService.findAll());
    }

    @PostMapping
    public ResponseEntity<Person> add(@Valid @RequestBody Person person) {
        Optional<Person> saved = personService.add(person);
        return saved.isPresent()
                ? ResponseEntity.ok(saved.get())
                : ResponseEntity.badRequest().build();
    }

    @PutMapping
    public ResponseEntity<Person> update(@Valid @RequestBody Person person) {
        Optional<Person> updated = personService.update(person);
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
    public ResponseEntity<Set<Map<String, Object>>> getPersonsByLastName(@RequestParam String lastName) {
        Optional<Set<Map<String, Object>>> personsInfoSet = personService.getPersonsByLastName(lastName);
        return personsInfoSet.isPresent()
                ? ResponseEntity.ok(personsInfoSet.get())
                : ResponseEntity.notFound().build();
    }

    @GetMapping(value = "/childAlert", params = "address")
    public ResponseEntity<Set<Map<String, Object>>> getChildrenByAddress(@RequestParam String address) {
        Optional<Set<Map<String, Object>>> childrenByAddress = personService.getChildrenByAddress(address);
        return childrenByAddress.isPresent()
                ? ResponseEntity.ok(childrenByAddress.get())
                : ResponseEntity.notFound().build();
    }

    @GetMapping(value = "/fire", params = "address")
    public ResponseEntity<Map<String, Object>> getPersonAndStationByAddress(@RequestParam String address) {
        Optional<Map<String, Object>> personAndStationByAddress = personService.getPersonAndStationByAddress(address);
        return personAndStationByAddress.isPresent()
                ? ResponseEntity.ok(personAndStationByAddress.get())
                : ResponseEntity.notFound().build();
    }

    @GetMapping(value = "/communityEmail", params = "city")
    public ResponseEntity<Set<String>> getEmailByCity(@RequestParam String city) {
        Optional<Set<String>> emailSet = personService.getEmailByCity(city);
        return emailSet.isPresent()
                ? ResponseEntity.ok(emailSet.get())
                : ResponseEntity.notFound().build();
    }
}
