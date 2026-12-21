package com.safetynet.alerts.repository.json;

import com.safetynet.alerts.model.Person;
import com.safetynet.alerts.repository.PersonRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Repository
@AllArgsConstructor
public class JsonPersonRepository implements PersonRepository {
    private final JsonDataStore dataStore;

    @Override
    public List<Person> findAll() {
        return dataStore.getAllPersons();
    }

    @Override
    public Optional<Person> findByFirstNameAndLastName(String firstName, String lastName) {
        return Optional.ofNullable(dataStore.getPerson(Person.buildKey(firstName, lastName)));
    }

    @Override
    public List<Person> findByLastName(String lastName) {
        return findAll().stream()
                .filter(person -> person.getLastName().equalsIgnoreCase(lastName))
                .toList();
    }

    @Override
    public List<Person> findByAddress(String address) {
        return findAll().stream()
                .filter(person -> person.getAddress().equalsIgnoreCase(address))
                .toList();
    }

    @Override
    public List<Person> findByCity(String city) {
        return findAll().stream()
                .filter(person -> person.getCity().equalsIgnoreCase(city))
                .toList();
    }

    @Override
    public Person save(Person person) {
        if (person == null || person.getFirstName().isEmpty() || person.getLastName().isEmpty()) {
            log.error("Can't add invalid or existing person");
            return null;
        }
        dataStore.savePerson(person.buildKey(), person);
        return person;
    }

    @Override
    public Person update(Person person) {
        if (person == null || findByFirstNameAndLastName(person.getFirstName(), person.getLastName()).isEmpty()) {
            log.error("Can't update non-existing or invalid person");
            return null;
        }
        dataStore.savePerson(person.buildKey(), person);
        return person;
    }

    @Override
    public boolean deleteByFirstNameAndLastName(String firstName, String lastName) {
        return dataStore.deletePerson(Person.buildKey(firstName, lastName));
    }
}
