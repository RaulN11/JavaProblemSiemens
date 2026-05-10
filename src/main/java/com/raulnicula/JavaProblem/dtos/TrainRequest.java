package com.raulnicula.JavaProblem.dtos;
import java.time.LocalTime;
public record TrainRequest(String trainNumber, Long routeId, LocalTime departureTime, int totalSeats) {}