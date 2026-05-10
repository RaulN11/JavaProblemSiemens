package com.raulnicula.JavaProblem.repositories;

import com.raulnicula.JavaProblem.model.Train;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrainRepository extends JpaRepository<Train, Long> {

    Optional<Train> findByTrainNumber(String trainNumber);
    List<Train> findByRouteId(Long routeId);
    @Query("""
        SELECT DISTINCT t FROM Train t
        JOIN t.route.stops s
        WHERE s.station.id = :stationId
    """)
    List<Train> findByStationId(Long stationId);
}