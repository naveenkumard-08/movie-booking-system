package com.example.movie.booking.system.service;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SchedulerService {
    private final Logger log = LoggerFactory.getLogger(SchedulerService.class);

    private final ScheduledExecutorService timeoutExecutor;
    private final BookingService bookingService;

    public SchedulerService(BookingService bookingService) {
        this.timeoutExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "hold-timeout");
            t.setDaemon(true);
            return t;
        });
        this.bookingService = bookingService;

        startTimer();
    }

    private void startTimer() {
        timeoutExecutor.scheduleWithFixedDelay(() -> {
            try {
                bookingService.resetAllHoldSeats();
            } catch (Exception e) {
                log.error("Unable to reset the held seats: {}", e.getMessage());
            }
        }, 5, 30, TimeUnit.SECONDS);
    }
}
