package com.safetynet.alerts.repository.json;

import com.safetynet.alerts.model.FireStation;
import com.safetynet.alerts.model.MedicalRecord;
import com.safetynet.alerts.model.Person;
import jakarta.annotation.PreDestroy;
import lombok.Getter;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class JsonDataStore {
    private final Map<String, Person> persons = new ConcurrentHashMap<>();
    private final Map<String, FireStation> fireStations = new ConcurrentHashMap<>();
    private final Map<String, MedicalRecord> medicalRecords = new ConcurrentHashMap<>();

    private final Path dataPath = Paths.get("src/main/resources/data.json");
    @Getter
    ObjectMapper objectMapper = JsonMapper.builder()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .build();

    public JsonDataStore() {
        loadFromFile();
    }

    @PreDestroy
    public void saveOnShutdown() {
        saveToFile();
    }

    private void parseJson(String json) {
        if (!json.isBlank()) {
            JsonNode jsonNode = objectMapper.readTree(json);
            String personJsonArray = jsonNode.get("persons").toString();
            List<Person> personList = objectMapper.readValue(personJsonArray, new TypeReference<>(){});
            personList.forEach((Person p) -> persons.put(p.generateKey(), p));

            String fireStationJsonArray = jsonNode.get("fireStations").toString();
            List<FireStation> fireStationList = objectMapper.readValue(fireStationJsonArray, new TypeReference<>(){});
            fireStationList.forEach((FireStation f) -> fireStations.put(f.generateKey(), f));

            String medicalRecordJsonArray = jsonNode.get("medicalRecords").toString();
            List<MedicalRecord> medicalRecordList = objectMapper.readValue(medicalRecordJsonArray, new TypeReference<>(){});
            medicalRecordList.forEach((MedicalRecord m) -> medicalRecords.put(m.generateKey(), m));
        } else {
            System.err.println("Error parsing JSON: No data");
        }
    }

    private void loadFromFile() {
        try {
            if (Files.exists(dataPath)) {
                String json = Files.readString(dataPath);
                if (!json.trim().isEmpty()) {
                    parseJson(json);
                } else {
                    System.err.println("Failed to load JSON file: File empty");
                }
            } else {
                System.err.println("Failed to load JSON file: File not found");
            }
        } catch (IOException e) {
            System.err.println("Failed to load JSON file: " + e.getMessage());
        }
    }

    private void saveToFile() {
        try {
            if (Files.exists(dataPath)) {
                Map<String, Object> json = new HashMap<>();
                json.put("persons", persons.values());
                json.put("fireStations", fireStations.values());
                json.put("medicalRecords", medicalRecords.values());
                objectMapper.writeValue(dataPath, json);
            } else {
                System.err.println("Failed to save JSON file: File not found");
            }
        } catch (JacksonException e) {
            System.err.println("Failed to save JSON file: " + e.getMessage());
        }
    }

    // Person
    void savePerson(String key, Person person) {
        persons.put(key, person);
    }

    boolean deletePerson(String key) {
        return persons.remove(key) != null;
    }

    Person getPerson(String key) {
        return persons.get(key);
    }

    List<Person> getAllPersons() {
        return new ArrayList<>(persons.values());
    }

    // Fire station
    void saveFireStation(String key, FireStation fireStation) {
        fireStations.put(key, fireStation);
    }

    boolean deleteFireStation(String key) {
        return fireStations.remove(key) != null;
    }

    FireStation getFireStation(String key) {
        return fireStations.get(key);
    }

    List<FireStation> getAllFireStations() {
        return new ArrayList<>(fireStations.values());
    }

    // Medical record
    void saveMedicalRecord(String key, MedicalRecord medicalRecord) {
        medicalRecords.put(key, medicalRecord);
    }

    boolean deleteMedicalRecord(String key) {
        return medicalRecords.remove(key) != null;
    }

    MedicalRecord getMedicalRecord(String key) {
        return medicalRecords.get(key);
    }

    List<MedicalRecord> getAllMedicalRecords() {
        return new ArrayList<>(medicalRecords.values());
    }
}
