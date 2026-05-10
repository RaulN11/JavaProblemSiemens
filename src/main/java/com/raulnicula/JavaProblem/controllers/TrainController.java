package com.raulnicula.JavaProblem.controllers;

import com.raulnicula.JavaProblem.dtos.TrainRequest;
import com.raulnicula.JavaProblem.dtos.TrainResponse;
import com.raulnicula.JavaProblem.model.Train;
import com.raulnicula.JavaProblem.services.TrainService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/trains")
@RequiredArgsConstructor
public class TrainController {

    private final TrainService trainService;

    @GetMapping
    public List<TrainResponse> findAll() {
        return trainService.findAll().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public TrainResponse findById(@PathVariable Long id) {
        return toResponse(trainService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TrainResponse create(@Valid @RequestBody TrainRequest req) {
        return toResponse(trainService.create(req.trainNumber(), req.routeId(), req.departureTime(), req.totalSeats()));
    }

    @PutMapping("/{id}")
    public TrainResponse update(@PathVariable Long id, @Valid @RequestBody TrainRequest req) {
        return toResponse(trainService.update(id, req.trainNumber(), req.routeId(), req.departureTime(), req.totalSeats()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        trainService.delete(id);
    }

    private TrainResponse toResponse(Train t) {
        return new TrainResponse(
                t.getId(),
                t.getTrainNumber(),
                t.getRoute().getId(),
                t.getRoute().getName(),
                t.getDepartureTime(),
                t.getTotalSeats(),
                t.availableSeats()
        );
    }
}