package com.safetynet.alerts.service;

import com.safetynet.alerts.dto.person.*;
import com.safetynet.alerts.mapper.PersonMapper;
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
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class PersonService {
    private final PersonRepository personRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final FireStationRepository fireStationRepository;
    private final PersonMapper personMapper;

    public Set<PersonDto> findAll() {
        List<Person> persons = personRepository.findAll();
        Set<PersonDto> personSet = new HashSet<>();
        persons.forEach(person -> personSet.add(personMapper.toDto(person)));

        return personSet;
    }

    public Optional<PersonDto> add(PersonDto personDto) {
        Optional<Person> person = personRepository.findByFirstNameAndLastName(
                personDto.getFirstName(),
                personDto.getLastName()
        );

        if (person.isEmpty()) {
            return Optional.ofNullable(personMapper.toDto(
                    personRepository.save(personMapper.fromDto(personDto))
            ));
        } else {
            return Optional.empty();
        }
    }

    public Optional<PersonDto> update(PersonDto personDto) {
        Optional<Person> existingPerson = personRepository.findByFirstNameAndLastName(
                personDto.getFirstName(),
                personDto.getLastName()
        );

        if (existingPerson.isPresent()) {
            personMapper.updateFromDto(personDto, existingPerson.get());
            return Optional.ofNullable(personMapper.toDto(
                    personRepository.update(existingPerson.get())
            ));
        } else {
            return Optional.empty();
        }
    }

    public Boolean remove(String firstName, String lastName) {
        return personRepository.deleteByFirstNameAndLastName(firstName, lastName);
    }

    public Optional<Set<PersonInfoDto>> getPersonsByLastName(String lastName) {
        Set<PersonInfoDto> personInfoSet = new HashSet<>();
        List<Person> persons = personRepository.findByLastName(lastName);
        List<MedicalRecord> medicalRecords = medicalRecordRepository.findByLastName(lastName);

        persons.forEach((person -> {
            MedicalRecord medicalRecord = medicalRecords.stream()
                    .filter(record -> record.getFirstName().equalsIgnoreCase(person.getFirstName()))
                    .findFirst()
                    .orElse(null);

            personInfoSet.add(PersonInfoDto.builder()
                    .firstName(person.getFirstName())
                    .lastName(person.getLastName())
                    .address(person.getAddress())
                    .city(person.getCity())
                    .zip(person.getZip())
                    .email(person.getEmail())
                    .age(PersonInfoUtils.getAge(medicalRecord))
                    .medications(PersonInfoUtils.getMedications(medicalRecord))
                    .allergies(PersonInfoUtils.getAllergies(medicalRecord))
                    .build());
        }));

        return persons.isEmpty()
                ? Optional.empty()
                : Optional.of(personInfoSet);
    }

    public Optional<Set<ChildInfoDto>> getChildrenByAddress(String address) {
        Set<ChildInfoDto> childInfoSet = new HashSet<>();

        List<Person> persons = personRepository.findByAddress(address);

        persons.forEach(person -> {
            Optional<MedicalRecord> medicalRecord = medicalRecordRepository
                    .findByFirstNameAndLastName(person.getFirstName(), person.getLastName());

            Integer age = PersonInfoUtils.getAge(medicalRecord.orElse(null));

            if (age != null && age <= 18) {
                    Set<HomeMemberDto> homeMembersInfo = new HashSet<>();

                    Set<Person> homeMemberSet = persons.stream()
                            .filter(member -> !member.generateKey().equalsIgnoreCase(person.generateKey()))
                            .collect(Collectors.toSet());

                    homeMemberSet.forEach(member -> {
                        Optional<MedicalRecord> memberMedicalRecord = medicalRecordRepository
                                .findByFirstNameAndLastName(member.getFirstName(), member.getLastName());

                        homeMembersInfo.add(HomeMemberDto.builder()
                                .firstName(member.getFirstName())
                                .lastName(member.getLastName())
                            .age(PersonInfoUtils.getAge(memberMedicalRecord.orElse(null)))
                                .build());
                    });

                    childInfoSet.add(ChildInfoDto.builder()
                            .firstName(person.getFirstName())
                            .lastName(person.getLastName())
                            .age(age)
                            .homeMembers(homeMembersInfo)
                            .build());
            }
        });

        return persons.isEmpty()
                ? Optional.empty()
                : Optional.of(childInfoSet);
    }

    public Optional<PersonsAndStationsDto> getPersonsAndStationsByAddress(String address) {
        Set<String> stations = new HashSet<>();
        List<FireStation> fireStations = fireStationRepository.findByAddress(address);
        fireStations.forEach(fireStation -> stations.add(fireStation.getStation()));

        List<Person> persons = personRepository.findByAddress(address);
        Set<PersonInfoDto> personInfoSet = new HashSet<>();

        persons.forEach(person -> {
            Optional<MedicalRecord> medicalRecord = medicalRecordRepository.findByFirstNameAndLastName(
                    person.getFirstName(), person.getLastName()
            );

            personInfoSet.add(PersonInfoDto.builder()
                    .firstName(person.getFirstName())
                    .lastName(person.getLastName())
                    .phone(person.getPhone())
                    .age(PersonInfoUtils.getAge(medicalRecord.orElse(null)))
                    .medications(PersonInfoUtils.getMedications(medicalRecord.orElse(null)))
                    .allergies(PersonInfoUtils.getAllergies(medicalRecord.orElse(null)))
                    .build());
        });

        return persons.isEmpty()
                ? Optional.empty()
                : Optional.of(PersonsAndStationsDto.builder()
                        .stations(stations)
                        .persons(personInfoSet)
                        .build());
    }

    public Optional<Set<String>> getEmailsByCity(String city) {
        List<Person> persons = personRepository.findByCity(city);
        Set<String> emailSet = new HashSet<>();

        persons.forEach(person -> {
            String email = person.getEmail();
            if (email != null) emailSet.add(email);
        });

        return persons.isEmpty()
                ? Optional.empty()
                : Optional.of(emailSet);
    }
}
