package com.safetynet.alerts.service;

import com.safetynet.alerts.model.FireStation;
import com.safetynet.alerts.repository.FireStationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FireStationService {
    @Autowired
    private FireStationRepository fireStationRepository;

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
}
