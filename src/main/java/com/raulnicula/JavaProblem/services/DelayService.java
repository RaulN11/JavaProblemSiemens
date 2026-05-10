package com.raulnicula.JavaProblem.services;

import com.raulnicula.JavaProblem.model.Booking;
import com.raulnicula.JavaProblem.model.BookingStatus;
import com.raulnicula.JavaProblem.model.Delay;
import com.raulnicula.JavaProblem.model.Train;
import com.raulnicula.JavaProblem.repositories.BookingRepository;
import com.raulnicula.JavaProblem.repositories.DelayRepository;
import com.raulnicula.JavaProblem.repositories.TrainRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DelayService {

    private final DelayRepository delayRepository;
    private final TrainRepository trainRepository;
    private final BookingRepository bookingRepository;
    private final NotificationService notificationService;

    @Transactional
    public Delay reportDelay(Long trainId, int delayMinutes) {
        Train train = trainRepository.findById(trainId)
                .orElseThrow(() -> new EntityNotFoundException("Train not found: " + trainId));

        Delay delay = Delay.builder()
                .train(train)
                .delayMinutes(delayMinutes)
                .build();

        Delay saved = delayRepository.save(delay);
        List<Booking> affected = bookingRepository.findByTrainIdAndStatus(trainId, BookingStatus.CONFIRMED);
        affected.forEach(booking -> notificationService.sendDelayNotification(booking, saved));
        return saved;
    }

    public List<Delay> findByTrain(Long trainId) {
        return delayRepository.findByTrainId(trainId);
    }
}