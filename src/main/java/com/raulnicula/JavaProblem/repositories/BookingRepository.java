package com.raulnicula.JavaProblem.repositories;

import com.raulnicula.JavaProblem.model.Booking;
import com.raulnicula.JavaProblem.model.BookingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByTrainId(Long trainId);
    List<Booking> findByCustomerEmail(String customerEmail);
    List<Booking> findByTrainIdAndStatus(Long trainId, BookingStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT COALESCE(SUM(b.numberOfSeats), 0) FROM Booking b
        WHERE b.train.id = :trainId
        AND b.status IN (com.raulnicula.JavaProblem.model.BookingStatus.CONFIRMED,
                         com.raulnicula.JavaProblem.model.BookingStatus.PENDING)
    """)
    int countBookedSeats(Long trainId);
}