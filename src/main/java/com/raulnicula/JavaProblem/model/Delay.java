package com.raulnicula.JavaProblem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "delays")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Delay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "train_id", nullable = false)
    private Train train;

    @Min(1)
    @Column(nullable = false)
    private int delayMinutes;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime reportedAt;

}