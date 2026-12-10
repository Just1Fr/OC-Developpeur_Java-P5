package com.safetynet.alerts.service;

import com.safetynet.alerts.model.MedicalRecord;
import com.safetynet.alerts.model.Person;
import com.safetynet.alerts.repository.MedicalRecordRepository;
import com.safetynet.alerts.repository.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class PersonService {
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private PersonRepository personRepository;
    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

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
            return Optional.ofNullable(personRepository.save(person));
        } else {
            return Optional.empty();
        }
    }

    public Boolean remove(String firstName, String lastName) {
        return personRepository.deleteByFirstNameAndLastName(firstName, lastName);
    }

    public List<Map<String, String>> getPersonsByLastName(String lastName) {
        List<Map<String, String>> result = new ArrayList<>();
        List<Person> persons = personRepository.findByLastName(lastName);
        List<MedicalRecord> medicalRecords = medicalRecordRepository.findByLastName(lastName);

        persons.forEach((person -> {
            MedicalRecord medicalRecord = medicalRecords.stream()
                    .filter(record -> record.getFirstName().equalsIgnoreCase(person.getFirstName()))
                    .findFirst()
                    .orElse(null);

            String age = "";
            String medications = "[]", allergies = "[]";

            if (medicalRecord != null) {
                age = String.valueOf(Period.between(medicalRecord.getBirthDate(), LocalDate.now()).getYears());
                medications = objectMapper.writeValueAsString(medicalRecord.getMedications());
                allergies = objectMapper.writeValueAsString(medicalRecord.getAllergies());
            }

            Map<String, String> personInfo = Map.of(
                    "firstName", person.getFirstName(),
                    "lastName", person.getLastName(),
                    "address", person.getAddress(),
                    "city", person.getCity(),
                    "zip", person.getZip(),
                    "age", age,
                    "email", person.getEmail(),
                    "medications", medications,
                    "allergies", allergies
            );

            result.add(personInfo);
        }));
        return result;
    }

    public Optional<List<Map<String, Object>>> getChildrenByAddress(String address) {
        List<Map<String, Object>> result = new ArrayList<>();
        List<Person> persons = personRepository.findByAddress(address);

        persons.forEach(person -> {
            Optional<MedicalRecord> medicalRecord = medicalRecordRepository
                    .findByFirstNameAndLastName(person.getFirstName(), person.getLastName());

            if (medicalRecord.isPresent()) {
                int age = Period.between(medicalRecord.get().getBirthDate(), LocalDate.now()).getYears();

                if (age <= 18) {
                    List<Map<String, String>> homeMembersInfo = new ArrayList<>();

                    List<Person> homeMembersList = persons.stream()
                            .filter(member -> !member.generateKey().equalsIgnoreCase(person.generateKey()))
                            .toList();

                    homeMembersList.forEach(member -> {
                        Optional<MedicalRecord> memberMedicalRecord = medicalRecordRepository
                                .findByFirstNameAndLastName(member.getFirstName(), member.getLastName());

                        String memberAgeStr = memberMedicalRecord.isPresent()
                                ? Integer.toString(Period.between(memberMedicalRecord.get().getBirthDate(), LocalDate.now()).getYears())
                                : "";

                        homeMembersInfo.add(Map.of(
                                "firstName", member.getFirstName(),
                                "lastName", member.getLastName(),
                                "age", memberAgeStr
                        ));
                    });

                    Map<String, Object> childInfo = Map.of(
                            "firstName", person.getFirstName(),
                            "lastName", person.getLastName(),
                            "age", Integer.toString(age),
                            "homeMembers", homeMembersInfo
                    );

                    result.add(childInfo);
                }
            }
        });

        return persons.isEmpty()
                ? Optional.empty()
                : Optional.of(result);
    }
}
