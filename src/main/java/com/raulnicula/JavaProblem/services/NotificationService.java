package com.raulnicula.JavaProblem.services;

import com.raulnicula.JavaProblem.model.Booking;
import com.raulnicula.JavaProblem.model.Delay;
import com.raulnicula.JavaProblem.model.RouteStop;
import com.raulnicula.JavaProblem.model.Train;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final JavaMailSender mailSender;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    public void sendBookingConfirmation(Booking booking) {
        RouteStop origin = booking.getOriginStop();
        RouteStop destination = booking.getDestinationStop();
        Train train = booking.getTrain();

        LocalTime departure = train.getDepartureTime().plusMinutes(origin.getDepartureOffsetMinutes());
        LocalTime arrival = train.getDepartureTime().plusMinutes(destination.getArrivalOffsetMinutes());

        String subject = "Your booking is confirmed!";
        String body = "You're all set! Train " + train.getTrainNumber()
                + " from " + origin.getStation().getName() + " (" + departure.format(TIME_FMT) + ")"
                + " to " + destination.getStation().getName() + " (" + arrival.format(TIME_FMT) + ")"
                + ", " + booking.getNumberOfSeats() + " seat(s).";

        send(booking.getCustomerEmail(), subject, body);
    }

    public void sendDelayNotification(Booking booking, Delay delay) {
        String subject = "Heads up – train " + delay.getTrain().getTrainNumber() + " is running late";
        String body = "Your train " + delay.getTrain().getTrainNumber()
                + " is running about " + delay.getDelayMinutes() + " minutes late today. Sorry for the inconvenience!";

        send(booking.getCustomerEmail(), subject, body);
    }

    private void send(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent to {}: {}", to, subject);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}