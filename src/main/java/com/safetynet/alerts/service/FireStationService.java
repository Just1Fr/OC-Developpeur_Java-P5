package com.safetynet.alerts.service;

import com.safetynet.alerts.model.FireStation;
import com.safetynet.alerts.model.MedicalRecord;
import com.safetynet.alerts.model.Person;
import com.safetynet.alerts.repository.FireStationRepository;
import com.safetynet.alerts.repository.MedicalRecordRepository;
import com.safetynet.alerts.repository.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class FireStationService {
    @Autowired
    private FireStationRepository fireStationRepository;
    @Autowired
    private PersonRepository personRepository;
    @Autowired
    private MedicalRecordRepository medicalRecordRepository;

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
            return Optional.ofNullable(fireStationRepository.save(new FireStation(address, newStation)));
        } else {
            return Optional.empty();
        }
    }

    public Boolean remove(String address, String station) {
        return fireStationRepository.deleteByAddressAndStation(address, station);
    }

    public Map<String, Object> getPersonByFireStationNumber(String station) {
        List<Map<String, String>> persons = new ArrayList<>();
        AtomicInteger adults = new AtomicInteger(0);
        AtomicInteger children = new AtomicInteger(0);

        List<FireStation> fireStations = fireStationRepository.findByStation(station);

        fireStations.forEach((fireStation -> {
            List<Person> personsAtAddress = personRepository.findByAddress(fireStation.getAddress());

            for (Person person : personsAtAddress) {
                Map<String, String> personInfo = Map.of(
                        "firstName", person.getFirstName(),
                        "lastName", person.getLastName(),
                        "address", person.getAddress(),
                        "city", person.getCity(),
                        "zip", person.getZip(),
                        "phone", person.getPhone()
                );
                if (!persons.contains(personInfo)) {
                    persons.add(personInfo);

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
            }
        }));

        return fireStations.isEmpty()
                ? Collections.emptyMap()
                : Map.of(
                    "adultsNum", adults.get(),
                    "childrenNum", children.get(),
                    "persons", persons
                );
    }
}
