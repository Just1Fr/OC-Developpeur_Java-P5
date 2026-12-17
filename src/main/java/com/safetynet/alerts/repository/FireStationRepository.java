package com.safetynet.alerts.repository;

import com.safetynet.alerts.model.FireStation;

import java.util.List;
import java.util.Optional;

public interface FireStationRepository {
    List<FireStation> findAll();

    Optional<FireStation> findByAddressAndStation(String address, String station);

    List<FireStation> findByAddress(String address);

    List<FireStation> findByStation(String station);

    FireStation save(FireStation fireStation);

    FireStation update(FireStation fireStation);

    boolean deleteByAddressAndStation(String address, String station);
}
