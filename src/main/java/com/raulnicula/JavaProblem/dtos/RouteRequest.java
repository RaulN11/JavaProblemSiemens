package com.raulnicula.JavaProblem.dtos;

import java.util.List;
public record RouteRequest(String name, List<StopDto> stops) {}