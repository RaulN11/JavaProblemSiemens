package com.raulnicula.JavaProblem.repositories;

import com.raulnicula.JavaProblem.model.Route;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RouteRepository extends JpaRepository<Route, Long> {

    Optional<Route> findByName(String name);
    @Query("""
        SELECT DISTINCT r FROM Route r
        JOIN r.stops origin
        JOIN r.stops destination
        WHERE origin.station.id = :originStationId
        AND destination.station.id = :destinationStationId
        AND origin.stopOrder < destination.stopOrder
    """)
    List<Route> findDirectRoutes(Long originStationId, Long destinationStationId);
}