package com.safetynet.alerts.controller;

import com.safetynet.alerts.model.Person;
import com.safetynet.alerts.service.PersonService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/person")
public class PersonController {
    @Autowired
    private PersonService personService;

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
    public ResponseEntity<List<Map<String, String>>> getPersonsByLastName(@RequestParam String lastName) {
        List<Map<String, String>> personsInfo = personService.getPersonsByLastName(lastName);
        return !personsInfo.isEmpty()
                ? ResponseEntity.ok(personsInfo)
                : ResponseEntity.notFound().build();
    }

    @GetMapping(value = "/childAlert", params = "address")
    public ResponseEntity<List<Map<String, Object>>> getChildrenByAddress(@RequestParam String address) {
        Optional<List<Map<String, Object>>> result = personService.getChildrenByAddress(address);
        return result.isPresent()
                ? ResponseEntity.ok(result.get())
                : ResponseEntity.notFound().build();
    }
}
