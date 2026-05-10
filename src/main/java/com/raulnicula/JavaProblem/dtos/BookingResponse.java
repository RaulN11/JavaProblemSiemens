package com.raulnicula.JavaProblem.dtos;
import java.time.LocalDateTime;
public record BookingResponse(Long id, String customerName, String customerEmail, Long trainId, String trainNumber, String originStation, String destinationStation, int numberOfSeats, String status, LocalDateTime bookedAt) {}