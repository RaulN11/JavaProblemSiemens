package com.raulnicula.JavaProblem.services;

import com.raulnicula.JavaProblem.model.*;
import com.raulnicula.JavaProblem.repositories.RouteRepository;
import com.raulnicula.JavaProblem.repositories.TrainRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class RouteSearchService {

    private final RouteRepository routeRepository;
    private final TrainRepository trainRepository;
    private final StationService stationService;

    public List<ConnectionResult> findConnections(Long originId, Long destinationId) {
        Station origin = stationService.findById(originId);
        Station destination = stationService.findById(destinationId);

        if (originId.equals(destinationId)) {
            throw new IllegalArgumentException("Origin and destination cannot be the same.");
        }

        List<ConnectionResult> results = new ArrayList<>();
        for (Route route : routeRepository.findDirectRoutes(originId, destinationId)) {
            for (Train train : trainRepository.findByRouteId(route.getId())) {
                RouteStop from = stopOnRoute(route, originId);
                RouteStop to = stopOnRoute(route, destinationId);
                results.add(new ConnectionResult(
                        train, from, to, null, null,
                        departureTime(train, from), arrivalTime(train, to)
                ));
            }
        }

        if (!results.isEmpty()) return results;
        for (Train firstTrain : trainRepository.findByStationId(originId)) {
            Route firstRoute = firstTrain.getRoute();
            RouteStop firstFrom = stopOnRouteOrNull(firstRoute, originId);
            if (firstFrom == null) continue;

            for (RouteStop changeover : stopsAfter(firstRoute, firstFrom)) {
                Long changeoverId = changeover.getStation().getId();

                for (Route secondRoute : routeRepository.findDirectRoutes(changeoverId, destinationId)) {
                    for (Train secondTrain : trainRepository.findByRouteId(secondRoute.getId())) {
                        RouteStop secondFrom = stopOnRoute(secondRoute, changeoverId);
                        RouteStop secondTo = stopOnRoute(secondRoute, destinationId);

                        LocalTime leg1Arrival = arrivalTime(firstTrain, changeover);
                        LocalTime leg2Departure = departureTime(secondTrain, secondFrom);

                        if (!leg2Departure.isBefore(leg1Arrival)) {
                            results.add(new ConnectionResult(
                                    firstTrain, firstFrom, changeover,
                                    secondTrain, secondFrom,
                                    departureTime(firstTrain, firstFrom),
                                    arrivalTime(secondTrain, secondTo)
                            ));
                        }
                    }
                }
            }
        }

        if (results.isEmpty()) {
            throw new NoSuchElementException(
                    "No connections found between " + origin.getName() + " and " + destination.getName()
            );
        }
        results.sort(Comparator.comparing(ConnectionResult::finalArrival));
        return results;
    }

    private LocalTime departureTime(Train train, RouteStop stop) {
        return train.getDepartureTime().plusMinutes(stop.getDepartureOffsetMinutes());
    }

    private LocalTime arrivalTime(Train train, RouteStop stop) {
        return train.getDepartureTime().plusMinutes(stop.getArrivalOffsetMinutes());
    }

    private List<RouteStop> stopsAfter(Route route, RouteStop from) {
        return route.getStops().stream()
                .filter(s -> s.getStopOrder() > from.getStopOrder())
                .toList();
    }

    private RouteStop stopOnRoute(Route route, Long stationId) {
        return route.getStops().stream()
                .filter(s -> s.getStation().getId().equals(stationId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Station " + stationId + " not on route " + route.getId()));
    }

    private RouteStop stopOnRouteOrNull(Route route, Long stationId) {
        return route.getStops().stream()
                .filter(s -> s.getStation().getId().equals(stationId))
                .findFirst()
                .orElse(null);
    }

    public record ConnectionResult(
            Train firstTrain,
            RouteStop from,
            RouteStop to,
            Train secondTrain,
            RouteStop changeoverStop,
            LocalTime firstDeparture,
            LocalTime finalArrival
    ) {
        public boolean isDirect() { return secondTrain == null; }
    }
}