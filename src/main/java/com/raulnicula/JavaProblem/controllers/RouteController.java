package com.raulnicula.JavaProblem.controllers;

import com.raulnicula.JavaProblem.dtos.RouteRequest;
import com.raulnicula.JavaProblem.dtos.RouteResponse;
import com.raulnicula.JavaProblem.dtos.StopResponse;
import com.raulnicula.JavaProblem.model.Route;
import com.raulnicula.JavaProblem.services.RouteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/routes")
@RequiredArgsConstructor
public class RouteController {

    private final RouteService routeService;

    @GetMapping
    public List<RouteResponse> findAll() {
        return routeService.findAll().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public RouteResponse findById(@PathVariable Long id) {
        return toResponse(routeService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RouteResponse create(@Valid @RequestBody RouteRequest req) {
        List<RouteService.StopRequest> stops = req.stops().stream()
                .map(s -> new RouteService.StopRequest(s.stationId(), s.arrivalOffsetMinutes(), s.departureOffsetMinutes()))
                .toList();
        return toResponse(routeService.create(req.name(), stops));
    }

    @PutMapping("/{id}")
    public RouteResponse update(@PathVariable Long id, @Valid @RequestBody RouteRequest req) {
        List<RouteService.StopRequest> stops = req.stops().stream()
                .map(s -> new RouteService.StopRequest(s.stationId(), s.arrivalOffsetMinutes(), s.departureOffsetMinutes()))
                .toList();
        return toResponse(routeService.update(id, req.name(), stops));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        routeService.delete(id);
    }

    private RouteResponse toResponse(Route r) {
        List<StopResponse> stops = r.getSortedStops().stream()
                .map(s -> new StopResponse(
                        s.getId(),
                        s.getStation().getId(),
                        s.getStation().getName(),
                        s.getStopOrder(),
                        s.getArrivalOffsetMinutes(),
                        s.getDepartureOffsetMinutes()))
                .toList();
        return new RouteResponse(r.getId(), r.getName(), stops);
    }
}