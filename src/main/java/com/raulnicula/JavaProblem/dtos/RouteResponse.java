package com.raulnicula.JavaProblem.dtos;
import java.util.List;
public record RouteResponse(Long id, String name, List<StopResponse> stops) {}