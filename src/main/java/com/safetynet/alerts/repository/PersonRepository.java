package com.safetynet.alerts.repository;

import com.safetynet.alerts.model.Person;

import java.util.List;
import java.util.Optional;

public interface PersonRepository {
    List<Person> findAll();

    Optional<Person> findByFirstNameAndLastName(String firstName, String lastName);

    List<Person> findByLastName(String lastName);

    List<Person> findByAddress(String address);

    List<Person> findByCity(String city);

    Person save(Person person);

    Person update(Person person);

    boolean deleteByFirstNameAndLastName(String firstName, String lastName);
}
