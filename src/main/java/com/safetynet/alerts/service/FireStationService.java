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
import com.safetynet.alerts.util.PersonInfoUtils;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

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
        Set<FireStationDto> fireStationDtos = new HashSet<>();
        fireStations.forEach(station -> fireStationDtos.add(fireStationMapper.toDto(station)));

        return fireStationDtos;
    }

    public Optional<FireStationDto> add(FireStation fireStation) {
        Optional<FireStation> existingFireStation = fireStationRepository
                .findByAddressAndStation(fireStation.getAddress(), fireStation.getStation());

        if (existingFireStation.isEmpty()) {
            return Optional.ofNullable(fireStationMapper.toDto(
                    fireStationRepository.save(fireStation)
            ));
        } else {
            return Optional.empty();
        }
    }

    public Optional<FireStationDto> update(String address, String station, String newStation) {
        Optional<FireStation> existingFireStation = fireStationRepository
                .findByAddressAndStation(address, station);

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
        Set<PersonInfoDto> personInfoDtos = new HashSet<>();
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

                if (personInfoDtos.add(personInfo)) {
                    Optional<MedicalRecord> medicalRecord = medicalRecordRepository
                            .findByFirstNameAndLastName(person.getFirstName(), person.getLastName());

                    Integer age = PersonInfoUtils.getAge(medicalRecord.orElse(null));

                    if (age != null && age >= 0 && age <= 18) {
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
                        .persons(personInfoDtos)
                        .build());
    }

    public Optional<Set<String>> getPhonesByStation(String station) {
        Set<String> phones = new HashSet<>();
        List<FireStation> fireStations = fireStationRepository.findByStation(station);

        fireStations.forEach(fireStation -> {
            List<Person> persons = personRepository.findByAddress(fireStation.getAddress());

            persons.forEach(person -> {
                String phone = person.getPhone();
                if (phone != null) phones.add(phone);
            });
        });

        return fireStations.isEmpty()
                ? Optional.empty()
                : Optional.of(phones);
    }

    public Optional<Set<PersonsAtAddressByStationDto>> getPersonsAtAddressByStations(List<String> stations) {
        Set<PersonsAtAddressByStationDto> personsAtAddressByStation = new HashSet<>();
        Set<FireStation> fireStations = new HashSet<>();

        stations.forEach(station -> {
            List<FireStation> foundFireStations = fireStationRepository.findByStation(station);

            if (!foundFireStations.isEmpty()) {
                Set<PersonsAtAddressDto> personsAtAddressDtos = new HashSet<>();
                fireStations.addAll(foundFireStations);

                fireStations.forEach(fireStation -> {
                    Set<PersonInfoDto> personInfoDtos = new HashSet<>();
                    Set<Person> persons = new HashSet<>(personRepository.findByAddress(fireStation.getAddress()));

                    persons.forEach(person -> {
                        Optional<MedicalRecord> medicalRecord = medicalRecordRepository
                                .findByFirstNameAndLastName(person.getFirstName(), person.getLastName());

                        personInfoDtos.add(PersonInfoDto.builder()
                                .firstName(person.getFirstName())
                                .lastName(person.getLastName())
                                .phone(person.getPhone())
                                .age(PersonInfoUtils.getAge(medicalRecord.orElse(null)))
                                .medications(PersonInfoUtils.getMedications(medicalRecord.orElse(null)))
                                .allergies(PersonInfoUtils.getAllergies(medicalRecord.orElse(null)))
                                .build());
                    });

                    personsAtAddressDtos.add(PersonsAtAddressDto.builder()
                            .address(fireStation.getAddress())
                            .persons(personInfoDtos)
                            .build());
                });

                personsAtAddressByStation.add(PersonsAtAddressByStationDto.builder()
                        .station(station)
                        .personsAtAddress(personsAtAddressDtos)
                        .build());
            }
        });

        return fireStations.isEmpty()
                ? Optional.empty()
                : Optional.of(personsAtAddressByStation);
    }
}
