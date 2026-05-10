package com.raulnicula.JavaProblem.dtos;
import java.time.LocalTime;
public record ConnectionResponse(boolean direct, String firstTrainNumber, String fromStation, String toStation, LocalTime firstDeparture, LocalTime finalArrival, String changeoverStation, String secondTrainNumber) {}