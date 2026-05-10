package com.raulnicula.JavaProblem.dtos;
import java.time.LocalDateTime;
public record DelayResponse(Long id, Long trainId, String trainNumber, int delayMinutes, LocalDateTime reportedAt) {}