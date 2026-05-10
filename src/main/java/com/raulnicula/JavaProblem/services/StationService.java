package com.raulnicula.JavaProblem.services;

import com.raulnicula.JavaProblem.model.Station;
import com.raulnicula.JavaProblem.repositories.StationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StationService {

    private final StationRepository stationRepository;

    public List<Station> findAll() {
        return stationRepository.findAll();
    }

    public Station findById(Long id) {
        return stationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Station not found: " + id));
    }

    public Station findByName(String name) {
        return stationRepository.findByName(name)
                .orElseThrow(() -> new EntityNotFoundException("Station not found: " + name));
    }

    @Transactional
    public Station create(Station station) {
        if (stationRepository.existsByName(station.getName())) {
            throw new IllegalArgumentException("Station already exists: " + station.getName());
        }
        return stationRepository.save(station);
    }

    @Transactional
    public Station update(Long id, Station updated) {
        Station existing = findById(id);
        existing.setName(updated.getName());
        existing.setCity(updated.getCity());
        return stationRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Station station = findById(id);
        stationRepository.delete(station);
    }
}