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
import java.util.concurrent.atomic.AtomicInteger;

@Service
@AllArgsConstructor
public class FireStationService {
    private final FireStationRepository fireStationRepository;
    private final PersonRepository personRepository;
    private final MedicalRecordRepository medicalRecordRepository;

    public List<FireStation> findAll() {
        return fireStationRepository.findAll();
    }

    public Optional<FireStation> add(FireStation fireStation) {
        if (fireStationRepository
                .findByAddressAndStation(fireStation.getAddress(), fireStation.getStation())
                .isEmpty()
        ) {
            return Optional.ofNullable(fireStationRepository.save(fireStation));
        } else {
            return Optional.empty();
        }
    }

    public Optional<FireStation> update(String address, String station, String newStation) {
        if (fireStationRepository.deleteByAddressAndStation(address, station)) {
            return Optional.ofNullable(fireStationRepository.update(new FireStation(address, newStation)));
        } else {
            return Optional.empty();
        }
    }

    public Boolean remove(String address, String station) {
        return fireStationRepository.deleteByAddressAndStation(address, station);
    }

    public Optional<Map<String, Object>> getPersonByFireStationNumber(String station) {
        Set<Map<String, String>> personInfoSet = new HashSet<>();
        AtomicInteger adults = new AtomicInteger(0);
        AtomicInteger children = new AtomicInteger(0);

        List<FireStation> fireStations = fireStationRepository.findByStation(station);

        fireStations.forEach((fireStation -> {
            List<Person> personsAtAddress = personRepository.findByAddress(fireStation.getAddress());

            personsAtAddress.forEach(person -> {
                Map<String, String> personInfo = Map.of(
                        "firstName", person.getFirstName(),
                        "lastName", person.getLastName(),
                        "address", person.getAddress(),
                        "city", person.getCity(),
                        "zip", person.getZip(),
                        "phone", person.getPhone()
                );

                if (personInfoSet.add(personInfo)) {
                    Optional<MedicalRecord> medicalRecord = medicalRecordRepository
                            .findByFirstNameAndLastName(person.getFirstName(), person.getLastName());

                    Optional<Integer> age = medicalRecord.isPresent()
                            ? Optional.of(Period.between(medicalRecord.get().getBirthDate(), LocalDate.now()).getYears())
                            : Optional.empty();

                    if (age.isPresent() && age.get() >= 0 && age.get() <= 18) {
                        children.incrementAndGet();
                    } else {
                        adults.incrementAndGet();
                    }
                }
            });
        }));

        return fireStations.isEmpty()
                ? Optional.empty()
                : Optional.of(Map.of(
                    "adultsNum", adults.get(),
                    "childrenNum", children.get(),
                    "persons", personInfoSet
                ));
    }

    public Optional<Set<String>> getPhoneByStation(String station) {
        Set<String> phoneSet = new HashSet<>();
        List<FireStation> fireStations = fireStationRepository.findByStation(station);

        fireStations.forEach(fireStation -> {
            List<Person> persons = personRepository.findByAddress(fireStation.getAddress());

            persons.forEach(person -> phoneSet.add(person.getPhone()));
        });

        return fireStations.isEmpty()
                ? Optional.empty()
                : Optional.of(phoneSet);
    }

    public Optional<Set<Map<String, Object>>> getPersonByAddressByStations(List<String> stations) {
        Set<Map<String, Object>> personByAddressByStationSet = new HashSet<>();
        Set<FireStation> fireStationSet = new HashSet<>();

        stations.forEach(station -> {
            List<FireStation> foundFireStations = fireStationRepository.findByStation(station);

            if (!foundFireStations.isEmpty()) {
                fireStationSet.addAll(foundFireStations);
                Set<Map<String, Object>> personByAddressSet = new HashSet<>();

                fireStationSet.forEach(fireStation -> {
                    Set<Person> persons = new HashSet<>(personRepository.findByAddress(fireStation.getAddress()));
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

                        personByAddressSet.add(Map.of(
                                "address", fireStation.getAddress(),
                                "persons", personInfoSet
                        ));
                    });
                });

                personByAddressByStationSet.add(Map.of(
                        "station", station,
                        "addresses", personByAddressSet
                ));
            }
        });

        return fireStationSet.isEmpty()
                ? Optional.empty()
                : Optional.of(personByAddressByStationSet);
    }
}
