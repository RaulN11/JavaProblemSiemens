package com.raulnicula.JavaProblem.controllers;

import com.raulnicula.JavaProblem.dtos.StationRequest;
import com.raulnicula.JavaProblem.dtos.StationResponse;
import com.raulnicula.JavaProblem.model.Station;
import com.raulnicula.JavaProblem.services.StationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/stations")
@RequiredArgsConstructor
public class StationController {
    private final StationService stationService;

    @GetMapping
    public List<StationResponse> findAll() {
        return stationService.findAll().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public StationResponse findById(@PathVariable Long id) {
        return toResponse(stationService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StationResponse create(@Valid @RequestBody StationRequest req) {
        Station s = new Station();
        s.setName(req.name());
        s.setCity(req.city());
        return toResponse(stationService.create(s));
    }

    @PutMapping("/{id}")
    public StationResponse update(@PathVariable Long id, @Valid @RequestBody StationRequest req) {
        Station s = new Station();
        s.setName(req.name());
        s.setCity(req.city());
        return toResponse(stationService.update(id, s));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        stationService.delete(id);
    }

    private StationResponse toResponse(Station s) {
        return new StationResponse(s.getId(), s.getName(), s.getCity());
    }
}