package com.example.movie.booking.system.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.movie.booking.common.ApiResponse;
import com.example.movie.booking.system.model.BookingRequest;
import com.example.movie.booking.system.model.Seat;
import com.example.movie.booking.system.service.BookingService;
import com.example.movie.booking.system.service.SeatService;

@RestController
@RequestMapping("api")
public class BookingController {
    private final BookingService bookingService;
    private final SeatService seatService;

    public BookingController(BookingService bookingService, SeatService seatService) {
        this.bookingService = bookingService;
        this.seatService = seatService;
    }

    @PostMapping("book")
    public ResponseEntity<?> bookTicket(@RequestHeader(value = "X-Auth-Header") String userId,
            @RequestBody BookingRequest request) {
        try {
            ApiResponse<?> response = bookingService.book(request, userId);
            if (response.isSucess())
                return ResponseEntity.accepted().body(response.data());
            else {
                return ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Failed to book the tickets: " + response.data());
            }
        } catch (RuntimeException e) {
            String messsage = String.format("Failed to book the ticket for bookId {} with error {}", request.id(),
                    e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(messsage);
        }
    }

    @GetMapping("seats/{showId}")
    public ResponseEntity<?> getAvaliableSeats(@PathVariable int showId) {
        List<Seat> seats = seatService.getAvalibleSeats(showId);

        return ResponseEntity.ok().body(seats);
    }

    @GetMapping("ping")
    public ResponseEntity<?> ping() {
        return ResponseEntity.ok("Service is healthy");
    }
}
