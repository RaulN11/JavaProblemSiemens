package com.raulnicula.JavaProblem.controllers;

import com.raulnicula.JavaProblem.dtos.BookingRequest;
import com.raulnicula.JavaProblem.dtos.BookingResponse;
import com.raulnicula.JavaProblem.model.Booking;
import com.raulnicula.JavaProblem.services.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/api/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse book(@Valid @RequestBody BookingRequest req) {
        Booking b = bookingService.book(
                req.trainId(), req.originStopId(), req.destinationStopId(),
                req.customerName(), req.customerEmail(), req.numberOfSeats());
        return toResponse(b);
    }

    @DeleteMapping("/api/bookings/{id}")
    public BookingResponse cancel(@PathVariable Long id) {
        return toResponse(bookingService.cancel(id));
    }

    @GetMapping("/api/bookings/my")
    public List<BookingResponse> findByEmail(@RequestParam String email) {
        return bookingService.findByCustomerEmail(email).stream().map(this::toResponse).toList();
    }

    @GetMapping("/api/admin/bookings/train/{trainId}")
    public List<BookingResponse> findByTrain(@PathVariable Long trainId) {
        return bookingService.findByTrain(trainId).stream().map(this::toResponse).toList();
    }

    private BookingResponse toResponse(Booking b) {
        return new BookingResponse(
                b.getId(),
                b.getCustomerName(),
                b.getCustomerEmail(),
                b.getTrain().getId(),
                b.getTrain().getTrainNumber(),
                b.getOriginStop().getStation().getName(),
                b.getDestinationStop().getStation().getName(),
                b.getNumberOfSeats(),
                b.getStatus().name(),
                b.getBookedAt()
        );
    }
}