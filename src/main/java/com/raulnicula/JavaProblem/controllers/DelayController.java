package com.raulnicula.JavaProblem.controllers;

import com.raulnicula.JavaProblem.dtos.DelayRequest;
import com.raulnicula.JavaProblem.dtos.DelayResponse;
import com.raulnicula.JavaProblem.model.Delay;
import com.raulnicula.JavaProblem.services.DelayService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/delays")
@RequiredArgsConstructor
public class DelayController {

    private final DelayService delayService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DelayResponse reportDelay(@Valid @RequestBody DelayRequest req) {
        return toResponse(delayService.reportDelay(req.trainId(), req.delayMinutes()));
    }

    public List<DelayResponse> findByTrain(@PathVariable Long trainId) {
        return delayService.findByTrain(trainId).stream().map(this::toResponse).toList();
    }

    private DelayResponse toResponse(Delay d) {
        return new DelayResponse(
                d.getId(),
                d.getTrain().getId(),
                d.getTrain().getTrainNumber(),
                d.getDelayMinutes(),
                d.getReportedAt()
        );
    }
}