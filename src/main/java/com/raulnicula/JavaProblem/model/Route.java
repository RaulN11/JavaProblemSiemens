package com.raulnicula.JavaProblem.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "routes")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Route {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @OneToMany(mappedBy = "route", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("stopOrder ASC")
    @Builder.Default
    @Getter(AccessLevel.NONE)
    private List<RouteStop> stops = new ArrayList<>();

    public List<RouteStop> getStops() {
        return stops;
    }

    public List<RouteStop> getSortedStops() {
        return stops.stream()
                .sorted(Comparator.comparingInt(RouteStop::getStopOrder))
                .collect(Collectors.toList());
    }

    public boolean containsStation(Station station){
        return stops.stream().anyMatch(s->s.getStation().getId().equals(station.getId()));
    }
}
