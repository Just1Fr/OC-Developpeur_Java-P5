package com.safetynet.alerts.service;

import com.safetynet.alerts.model.FireStation;
import com.safetynet.alerts.model.MedicalRecord;
import com.safetynet.alerts.model.Person;
import com.safetynet.alerts.repository.FireStationRepository;
import com.safetynet.alerts.repository.MedicalRecordRepository;
import com.safetynet.alerts.repository.PersonRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.*;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class PersonService {
    private final PersonRepository personRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final FireStationRepository fireStationRepository;

    public List<Person> findAll() {
        return personRepository.findAll();
    }

    public Optional<Person> add(Person person) {
        if (personRepository.findByFirstNameAndLastName(person.getFirstName(), person.getLastName()).isEmpty()) {
            return Optional.ofNullable(personRepository.save(person));
        } else {
            return Optional.empty();
        }
    }

    public Optional<Person> update(Person person) {
        if (personRepository.findByFirstNameAndLastName(person.getFirstName(), person.getLastName()).isPresent()) {
            return Optional.ofNullable(personRepository.update(person));
        } else {
            return Optional.empty();
        }
    }

    public Boolean remove(String firstName, String lastName) {
        return personRepository.deleteByFirstNameAndLastName(firstName, lastName);
    }

    public Optional<Set<Map<String, Object>>> getPersonsByLastName(String lastName) {
        Set<Map<String, Object>> personInfoSet = new HashSet<>();
        List<Person> persons = personRepository.findByLastName(lastName);
        List<MedicalRecord> medicalRecords = medicalRecordRepository.findByLastName(lastName);

        persons.forEach((person -> {
            MedicalRecord medicalRecord = medicalRecords.stream()
                    .filter(record -> record.getFirstName().equalsIgnoreCase(person.getFirstName()))
                    .findFirst()
                    .orElse(null);

            Integer age = null;
            List<String> medications = null;
            List<String> allergies = null;

            if (medicalRecord != null) {
                age = Period.between(medicalRecord.getBirthDate(), LocalDate.now()).getYears();
                medications = medicalRecord.getMedications();
                allergies = medicalRecord.getAllergies();
            }

            Map<String, Object> personInfo = Map.of(
                    "firstName", person.getFirstName(),
                    "lastName", person.getLastName(),
                    "address", person.getAddress(),
                    "city", person.getCity(),
                    "zip", person.getZip(),
                    "age", age != null ? age : "",
                    "email", person.getEmail(),
                    "medications", medications != null ? medications : "",
                    "allergies", allergies != null ? allergies : ""
            );

            personInfoSet.add(personInfo);
        }));

        return persons.isEmpty()
                ? Optional.empty()
                : Optional.of(personInfoSet);
    }

    public Optional<Set<Map<String, Object>>> getChildrenByAddress(String address) {
        Set<Map<String, Object>> childInfoSet = new HashSet<>();
        List<Person> persons = personRepository.findByAddress(address);

        persons.forEach(person -> {
            Optional<MedicalRecord> medicalRecord = medicalRecordRepository
                    .findByFirstNameAndLastName(person.getFirstName(), person.getLastName());

            if (medicalRecord.isPresent()) {
                int age = Period.between(medicalRecord.get().getBirthDate(), LocalDate.now()).getYears();

                if (age <= 18) {
                    Set<Map<String, Object>> homeMembersInfo = new HashSet<>();

                    Set<Person> homeMembersSet = persons.stream()
                            .filter(member -> !member.generateKey().equalsIgnoreCase(person.generateKey()))
                            .collect(Collectors.toSet());

                    homeMembersSet.forEach(member -> {
                        Optional<MedicalRecord> memberMedicalRecord = medicalRecordRepository
                                .findByFirstNameAndLastName(member.getFirstName(), member.getLastName());

                        Integer memberAge = memberMedicalRecord.isPresent()
                                ? Period.between(memberMedicalRecord.get().getBirthDate(), LocalDate.now()).getYears()
                                : null;

                        homeMembersInfo.add(Map.of(
                                "firstName", member.getFirstName(),
                                "lastName", member.getLastName(),
                                "age", memberAge != null ? memberAge : ""
                        ));
                    });

                    Map<String, Object> childInfo = Map.of(
                            "firstName", person.getFirstName(),
                            "lastName", person.getLastName(),
                            "age", age,
                            "homeMembers", homeMembersInfo
                    );

                    childInfoSet.add(childInfo);
                }
            }
        });

        return persons.isEmpty()
                ? Optional.empty()
                : Optional.of(childInfoSet);
    }

    public Optional<Map<String, Object>> getPersonAndStationByAddress(String address) {
        Set<String> stations = new HashSet<>();
        List<FireStation> fireStations = fireStationRepository.findByAddress(address);
        fireStations.forEach(fireStation -> stations.add(fireStation.getStation()));

        List<Person> persons = personRepository.findByAddress(address);
        Set<Map<String, Object>> personInfoSet = new HashSet<>();

        persons.forEach(person -> {
            Optional<MedicalRecord> medicalRecord = medicalRecordRepository.findByFirstNameAndLastName(
                    person.getFirstName(), person.getLastName()
            );

            Integer age = null;
            List<String> medications = null;
            List<String> allergies = null;

            if (medicalRecord.isPresent()) {
                age = Period.between(medicalRecord.get().getBirthDate(), LocalDate.now()).getYears();
                medications = medicalRecord.get().getMedications();
                allergies = medicalRecord.get().getAllergies();
            }

            personInfoSet.add(Map.of(
                    "firstName", person.getFirstName(),
                    "lastName", person.getLastName(),
                    "phone", person.getPhone(),
                    "age", age != null ? age : "",
                    "medications", medications != null ? medications : "",
                    "allergies", allergies != null ? allergies : ""
            ));
        });

        return persons.isEmpty()
                ? Optional.empty()
                : Optional.of(Map.of(
                        "stations", stations,
                        "persons", personInfoSet
                ));
    }

    public Optional<Set<String>> getEmailByCity(String city) {
        List<Person> persons = personRepository.findByCity(city);
        Set<String> emailSet = new HashSet<>();

        persons.forEach(person -> emailSet.add(person.getEmail()));

        return persons.isEmpty()
                ? Optional.empty()
                : Optional.of(emailSet);
    }
}
