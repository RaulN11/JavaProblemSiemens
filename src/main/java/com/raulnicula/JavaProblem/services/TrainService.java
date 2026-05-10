package com.raulnicula.JavaProblem.services;

import com.raulnicula.JavaProblem.model.Route;
import com.raulnicula.JavaProblem.model.Train;
import com.raulnicula.JavaProblem.repositories.RouteRepository;
import com.raulnicula.JavaProblem.repositories.TrainRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TrainService {

    private final TrainRepository trainRepository;
    private final RouteRepository routeRepository;

    public List<Train> findAll() {
        return trainRepository.findAll();
    }

    public Train findById(Long id) {
        return trainRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Train not found: " + id));
    }

    public Train findByTrainNumber(String trainNumber) {
        return trainRepository.findByTrainNumber(trainNumber)
                .orElseThrow(() -> new EntityNotFoundException("Train not found: " + trainNumber));
    }

    @Transactional
    public Train create(String trainNumber, Long routeId, LocalTime departureTime, int totalSeats) {
        if (trainRepository.findByTrainNumber(trainNumber).isPresent()) {
            throw new IllegalArgumentException("Train number already exists: " + trainNumber);
        }
        Route route = routeRepository.findById(routeId)
                .orElseThrow(() -> new EntityNotFoundException("Route not found: " + routeId));

        Train train = Train.builder()
                .trainNumber(trainNumber)
                .route(route)
                .departureTime(departureTime)
                .totalSeats(totalSeats)
                .build();

        return trainRepository.save(train);
    }

    @Transactional
    public Train update(Long id, String trainNumber, Long routeId, LocalTime departureTime, int totalSeats) {
        Train train = findById(id);
        Route route = routeRepository.findById(routeId)
                .orElseThrow(() -> new EntityNotFoundException("Route not found: " + routeId));

        train.setTrainNumber(trainNumber);
        train.setRoute(route);
        train.setDepartureTime(departureTime);
        train.setTotalSeats(totalSeats);

        return trainRepository.save(train);
    }

    @Transactional
    public void delete(Long id) {
        trainRepository.delete(findById(id));
    }
}