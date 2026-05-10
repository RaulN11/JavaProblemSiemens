package com.raulnicula.JavaProblem.dtos;
public record BookingRequest(Long trainId, Long originStopId, Long destinationStopId, String customerName, String customerEmail, int numberOfSeats) {}