package com.raulnicula.JavaProblem.services;

import com.raulnicula.JavaProblem.model.Booking;
import com.raulnicula.JavaProblem.model.BookingStatus;
import com.raulnicula.JavaProblem.model.RouteStop;
import com.raulnicula.JavaProblem.model.Train;
import com.raulnicula.JavaProblem.repositories.BookingRepository;
import com.raulnicula.JavaProblem.repositories.RouteStopRepository;
import com.raulnicula.JavaProblem.repositories.TrainRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final TrainRepository trainRepository;
    private final RouteStopRepository routeStopRepository;
    private final NotificationService notificationService;

    @Transactional
    public Booking book(Long trainId, Long originStopId, Long destinationStopId,
                        String customerName, String customerEmail, int numberOfSeats) {
        Train train = trainRepository.findById(trainId)
                .orElseThrow(() -> new EntityNotFoundException("Train not found: " + trainId));
        RouteStop originStop = routeStopRepository.findById(originStopId)
                .orElseThrow(() -> new EntityNotFoundException("Origin stop not found: " + originStopId));
        RouteStop destinationStop = routeStopRepository.findById(destinationStopId)
                .orElseThrow(() -> new EntityNotFoundException("Destination stop not found: " + destinationStopId));
        validateStops(train, originStop, destinationStop);

        int bookedSeats = bookingRepository.countBookedSeats(trainId);
        int availableSeats = train.getTotalSeats() - bookedSeats;
        if (numberOfSeats > availableSeats) {
            throw new IllegalStateException(
                    "Not enough seats available. Requested: " + numberOfSeats + ", available: " + availableSeats
            );
        }

        Booking booking = Booking.builder()
                .train(train)
                .originStop(originStop)
                .destinationStop(destinationStop)
                .customerName(customerName)
                .customerEmail(customerEmail)
                .numberOfSeats(numberOfSeats)
                .status(BookingStatus.CONFIRMED)
                .build();

        Booking saved = bookingRepository.save(booking);
        notificationService.sendBookingConfirmation(saved);
        return saved;
    }

    @Transactional
    public Booking cancel(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found: " + bookingId));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Booking is already cancelled.");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        return bookingRepository.save(booking);
    }

    public List<Booking> findByTrain(Long trainId) {
        return bookingRepository.findByTrainId(trainId);
    }

    public List<Booking> findByCustomerEmail(String email) {
        return bookingRepository.findByCustomerEmail(email);
    }

    private void validateStops(Train train, RouteStop origin, RouteStop destination) {
        Long routeId = train.getRoute().getId();
        if (!origin.getRoute().getId().equals(routeId)) {
            throw new IllegalArgumentException("Origin stop does not belong to this train's route.");
        }
        if (!destination.getRoute().getId().equals(routeId)) {
            throw new IllegalArgumentException("Destination stop does not belong to this train's route.");
        }
        if (origin.getStopOrder() >= destination.getStopOrder()) {
            throw new IllegalArgumentException("Origin must come before destination on the route.");
        }
    }
}