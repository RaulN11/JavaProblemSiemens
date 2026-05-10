package com.raulnicula.JavaProblem.services;

import com.raulnicula.JavaProblem.model.Route;
import com.raulnicula.JavaProblem.model.RouteStop;
import com.raulnicula.JavaProblem.model.Station;
import com.raulnicula.JavaProblem.repositories.RouteRepository;
import com.raulnicula.JavaProblem.repositories.StationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RouteService {

    private final RouteRepository routeRepository;
    private final StationRepository stationRepository;

    public List<Route> findAll() {
        return routeRepository.findAll();
    }

    public Route findById(Long id) {
        return routeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Route not found: " + id));
    }

    @Transactional
    public Route create(String name, List<StopRequest> stopRequests) {
        if (stopRequests.size() < 2) {
            throw new IllegalArgumentException("A route must have at least 2 stations.");
        }

        Route route = Route.builder().name(name).build();

        for (int i = 0; i < stopRequests.size(); i++) {
            StopRequest req = stopRequests.get(i);
            Station station = stationRepository.findById(req.stationId())
                    .orElseThrow(() -> new EntityNotFoundException("Station not found: " + req.stationId()));

            RouteStop stop = RouteStop.builder()
                    .route(route)
                    .station(station)
                    .stopOrder(i)
                    .arrivalOffsetMinutes(req.arrivalOffsetMinutes())
                    .departureOffsetMinutes(req.departureOffsetMinutes())
                    .build();

            route.getStops().add(stop);
        }

        return routeRepository.save(route);
    }
    @Transactional
    public Route update(Long id, String name, List<StopRequest> stopRequests) {
        Route route = findById(id);
        route.setName(name);
        route.getStops().clear();

        for (int i = 0; i < stopRequests.size(); i++) {
            StopRequest req = stopRequests.get(i);
            Station station = stationRepository.findById(req.stationId())
                    .orElseThrow(() -> new EntityNotFoundException("Station not found: " + req.stationId()));

            RouteStop stop = RouteStop.builder()
                    .route(route)
                    .station(station)
                    .stopOrder(i)
                    .arrivalOffsetMinutes(req.arrivalOffsetMinutes())
                    .departureOffsetMinutes(req.departureOffsetMinutes())
                    .build();

            route.getStops().add(stop);
        }

        return routeRepository.save(route);
    }

    @Transactional
    public void delete(Long id) {
        routeRepository.delete(findById(id));
    }

    public record StopRequest(Long stationId, int arrivalOffsetMinutes, int departureOffsetMinutes) {}
}