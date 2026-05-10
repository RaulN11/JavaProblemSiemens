package com.raulnicula.JavaProblem.dtos;
public record StopResponse(Long id, Long stationId, String stationName, int stopOrder, int arrivalOffsetMinutes, int departureOffsetMinutes) {}