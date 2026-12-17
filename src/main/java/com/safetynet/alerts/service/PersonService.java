package com.safetynet.alerts.service;

import com.safetynet.alerts.dto.person.*;
import com.safetynet.alerts.mapper.PersonMapper;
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

            Integer age = null;
            List<String> medications = null;
            List<String> allergies = null;

            if (medicalRecord != null) {
                age = Period.between(medicalRecord.getBirthDate(), LocalDate.now()).getYears();
                medications = medicalRecord.getMedications();
                allergies = medicalRecord.getAllergies();
            }

            personInfoSet.add(PersonInfoDto.builder()
                    .firstName(person.getFirstName())
                    .lastName(person.getLastName())
                    .address(person.getAddress())
                    .city(person.getCity())
                    .zip(person.getZip())
                    .age(age)
                    .email(person.getEmail())
                    .medications(medications)
                    .allergies(allergies)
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

            if (medicalRecord.isPresent()) {
                int age = Period.between(medicalRecord.get().getBirthDate(), LocalDate.now()).getYears();

                if (age <= 18) {
                    Set<HomeMemberDto> homeMembersInfo = new HashSet<>();

                    Set<Person> homeMemberSet = persons.stream()
                            .filter(member -> !member.generateKey().equalsIgnoreCase(person.generateKey()))
                            .collect(Collectors.toSet());

                    homeMemberSet.forEach(member -> {
                        Optional<MedicalRecord> memberMedicalRecord = medicalRecordRepository
                                .findByFirstNameAndLastName(member.getFirstName(), member.getLastName());

                        Integer memberAge = memberMedicalRecord.isPresent()
                                ? Period.between(memberMedicalRecord.get().getBirthDate(), LocalDate.now()).getYears()
                                : null;

                        homeMembersInfo.add(HomeMemberDto.builder()
                                .firstName(member.getFirstName())
                                .lastName(member.getLastName())
                                .age(memberAge)
                                .build());
                    });

                    childInfoSet.add(ChildInfoDto.builder()
                            .firstName(person.getFirstName())
                            .lastName(person.getLastName())
                            .age(age)
                            .homeMembers(homeMembersInfo)
                            .build());
                }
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

        persons.forEach(person -> emailSet.add(person.getEmail()));

        return persons.isEmpty()
                ? Optional.empty()
                : Optional.of(emailSet);
    }
}
