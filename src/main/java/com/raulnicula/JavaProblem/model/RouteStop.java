package com.raulnicula.JavaProblem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RouteStop {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    @ManyToOne(optional = false)
    @JoinColumn(name = "station_id", nullable = false)
    private Station station;

    @Min(0)
    @Column(name = "stop_order", nullable = false)
    private int stopOrder;

    @Min(0)
    @Column(nullable = false)
    private int arrivalOffsetMinutes;

    @Min(0)
    @Column(nullable = false)
    private int departureOffsetMinutes;
}
