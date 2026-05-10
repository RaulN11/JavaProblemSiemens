package com.raulnicula.JavaProblem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "trains")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Train {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String trainNumber;

    @ManyToOne(optional = false)
    @JoinColumn(name = "route_id")
    private Route route;

    @Column(nullable = false)
    private LocalTime departureTime;

    @Min(1)
    @Column(nullable = false)
    private int totalSeats;

    @OneToMany(mappedBy = "train", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Booking> bookings = new ArrayList<>();

    @OneToMany(mappedBy = "train", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Delay> delays = new ArrayList<>();
    public int bookedSeats() {
        return bookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED
                        || b.getStatus() == BookingStatus.PENDING)
                .mapToInt(Booking::getNumberOfSeats)
                .sum();
    }
    public int availableSeats() {
        return totalSeats - bookedSeats();
    }
}
