package com.safetynet.alerts.service;

import com.safetynet.alerts.dto.firestation.FireStationDto;
import com.safetynet.alerts.dto.firestation.PersonsAtAddressByStationDto;
import com.safetynet.alerts.dto.firestation.PersonsByStationDto;
import com.safetynet.alerts.dto.person.PersonInfoDto;
import com.safetynet.alerts.dto.person.PersonsAtAddressDto;
import com.safetynet.alerts.mapper.FireStationMapper;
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
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@AllArgsConstructor
public class FireStationService {
    private final FireStationRepository fireStationRepository;
    private final PersonRepository personRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final FireStationMapper fireStationMapper;

    public Set<FireStationDto> findAll() {
        List<FireStation> fireStations = fireStationRepository.findAll();
        Set<FireStationDto> fireStationSet = new HashSet<>();
        fireStations.forEach(station -> fireStationSet.add(fireStationMapper.toDto(station)));

        return fireStationSet;
    }

    public Optional<FireStationDto> add(FireStationDto fireStationDto) {
        Optional<FireStation> fireStation = fireStationRepository.findByAddressAndStation(
                fireStationDto.getAddress(),
                fireStationDto.getStation()
        );

        if (fireStation.isEmpty()) {
            return Optional.ofNullable(fireStationMapper.toDto(
                    fireStationRepository.save(fireStationMapper.fromDto(fireStationDto))
            ));
        } else {
            return Optional.empty();
        }
    }

    public Optional<FireStationDto> update(String address, String station, String newStation) {
        Optional<FireStation> existingFireStation = fireStationRepository.findByAddressAndStation(
                address,
                station
        );

        if (existingFireStation.isPresent()) {
            FireStationDto fireStationDto = FireStationDto.builder()
                    .address(address)
                    .station(newStation)
                    .build();

            fireStationMapper.updateFromDto(fireStationDto, existingFireStation.get());
            return Optional.ofNullable(fireStationMapper.toDto(
                    fireStationRepository.update(existingFireStation.get())
            ));
        } else {
            return Optional.empty();
        }
    }

    public Boolean remove(String address, String station) {
        return fireStationRepository.deleteByAddressAndStation(address, station);
    }

    public Optional<PersonsByStationDto> getPersonsByStation(String station) {
        Set<PersonInfoDto> personInfoSet = new HashSet<>();
        AtomicInteger adults = new AtomicInteger(0);
        AtomicInteger children = new AtomicInteger(0);

        List<FireStation> fireStations = fireStationRepository.findByStation(station);

        fireStations.forEach(fireStation -> {
            List<Person> personsAtAddress = personRepository.findByAddress(fireStation.getAddress());

            personsAtAddress.forEach(person -> {
                PersonInfoDto personInfo = PersonInfoDto.builder()
                        .firstName(person.getFirstName())
                        .lastName(person.getLastName())
                        .address(person.getAddress())
                        .city(person.getCity())
                        .zip(person.getZip())
                        .phone(person.getPhone())
                        .build();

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
        });

        return fireStations.isEmpty()
                ? Optional.empty()
                : Optional.ofNullable(PersonsByStationDto.builder()
                        .adults(adults.get())
                        .children(children.get())
                        .persons(personInfoSet)
                        .build());
    }

    public Optional<Set<String>> getPhonesByStation(String station) {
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

    public Optional<Set<PersonsAtAddressByStationDto>> getPersonsAtAddressByStations(List<String> stations) {
        Set<PersonsAtAddressByStationDto> personsAtAddressByStation = new HashSet<>();
        Set<FireStation> fireStationSet = new HashSet<>();

        stations.forEach(station -> {
            List<FireStation> foundFireStations = fireStationRepository.findByStation(station);

            if (!foundFireStations.isEmpty()) {
                fireStationSet.addAll(foundFireStations);
                Set<PersonsAtAddressDto> personsAtAddressSet = new HashSet<>();

                fireStationSet.forEach(fireStation -> {
                    Set<Person> persons = new HashSet<>(personRepository.findByAddress(fireStation.getAddress()));
                    Set<PersonInfoDto> personInfoSet = new HashSet<>();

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

                        personInfoSet.add(PersonInfoDto.builder()
                                .firstName(person.getFirstName())
                                .lastName(person.getLastName())
                                .phone(person.getPhone())
                                .age(age)
                                .medications(medications)
                                .allergies(allergies)
                                .build());
                    });

                    personsAtAddressSet.add(PersonsAtAddressDto.builder()
                            .address(fireStation.getAddress())
                            .persons(personInfoSet)
                            .build());
                });

                personsAtAddressByStation.add(PersonsAtAddressByStationDto.builder()
                        .station(station)
                        .personsAtAddress(personsAtAddressSet)
                        .build());
            }
        });

        return fireStationSet.isEmpty()
                ? Optional.empty()
                : Optional.of(personsAtAddressByStation);
    }
}
