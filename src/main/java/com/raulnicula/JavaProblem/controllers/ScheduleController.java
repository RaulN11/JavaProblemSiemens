package com.raulnicula.JavaProblem.controllers;

import com.raulnicula.JavaProblem.dtos.ConnectionResponse;
import com.raulnicula.JavaProblem.services.RouteSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final RouteSearchService routeSearchService;

    @GetMapping("/connections")
    public List<ConnectionResponse> findConnections(@RequestParam Long originId, @RequestParam Long destinationId) {
        return routeSearchService.findConnections(originId, destinationId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ConnectionResponse toResponse(RouteSearchService.ConnectionResult c) {
        String changeoverStation = null;
        String secondTrainNumber = null;

        if (!c.isDirect()) {
            changeoverStation = c.to().getStation().getName();
            secondTrainNumber = c.secondTrain().getTrainNumber();
        }

        return new ConnectionResponse(
                c.isDirect(),
                c.firstTrain().getTrainNumber(),
                c.from().getStation().getName(),
                c.isDirect() ? c.to().getStation().getName()
                        : c.secondTrain().getRoute().getStops().stream()
                        .filter(s -> s.getStation().getId()
                                .equals(c.to().getStation().getId()))
                        .findFirst()
                        .map(s -> s.getStation().getName())
                        .orElse("?"),
                c.firstDeparture(),
                c.finalArrival(),
                changeoverStation,
                secondTrainNumber
        );
    }
}