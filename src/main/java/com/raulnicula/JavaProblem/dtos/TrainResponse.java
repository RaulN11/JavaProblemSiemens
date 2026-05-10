package com.raulnicula.JavaProblem.dtos;
import java.time.LocalTime;
public record TrainResponse(Long id, String trainNumber, Long routeId, String routeName, LocalTime departureTime, int totalSeats, int availableSeats) {}