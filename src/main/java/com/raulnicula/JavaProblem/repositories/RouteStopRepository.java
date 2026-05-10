package com.raulnicula.JavaProblem.repositories;

import com.raulnicula.JavaProblem.model.RouteStop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RouteStopRepository extends JpaRepository<RouteStop, Long> {
    List<RouteStop> findByRouteIdOrderByStopOrderAsc(Long routeId);
    Optional<RouteStop> findByRouteIdAndStationId(Long routeId, Long stationId);
}
