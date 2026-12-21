package com.safetynet.alerts.repository.json;

import com.safetynet.alerts.model.FireStation;
import com.safetynet.alerts.repository.FireStationRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Repository
@AllArgsConstructor
public class JsonFireStationRepository implements FireStationRepository {
    private final JsonDataStore dataStore;

    @Override
    public List<FireStation> findAll() {
        return dataStore.getAllFireStations();
    }

    @Override
    public Optional<FireStation> findByAddressAndStation(String address, String station) {
        return Optional.ofNullable(dataStore.getFireStation(FireStation.buildKey(address, station)));
    }

    @Override
    public List<FireStation> findByAddress(String address) {
        return findAll().stream()
                .filter(fireStation -> fireStation.getAddress().equalsIgnoreCase(address))
                .toList();
    }

    @Override
    public List<FireStation> findByStation(String station) {
        return findAll().stream()
                .filter(fireStation -> fireStation.getStation().equalsIgnoreCase(station))
                .toList();
    }

    @Override
    public FireStation save(FireStation fireStation) {
        if (fireStation == null || fireStation.getAddress().isEmpty() || fireStation.getStation().isEmpty()) {
            log.error("Can't add invalid or existing fire station");
            return null;
        }
        dataStore.saveFireStation(fireStation.buildKey(), fireStation);
        return fireStation;
    }

    @Override
    public FireStation update(FireStation fireStation) {
        if (fireStation == null || findByAddressAndStation(fireStation.getAddress(), fireStation.getAddress()).isEmpty()) {
            log.error("Can't update non-existing or invalid fire station");
            return null;
        }
        dataStore.saveFireStation(fireStation.buildKey(), fireStation);
        return fireStation;
    }

    @Override
    public boolean deleteByAddressAndStation(String address, String station) {
        return dataStore.deleteFireStation(FireStation.buildKey(address, station));
    }
}
