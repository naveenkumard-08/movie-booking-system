package com.example.movie.booking.system.service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.movie.booking.system.event.BookingEvent;
import com.example.movie.booking.system.event.NotificationEvent;
import com.example.movie.booking.system.model.BookingEventRequest;
import com.example.movie.booking.system.model.BookingRequest;
import com.example.movie.booking.system.model.CurrentBookingStatus;
import com.example.movie.booking.system.model.Seat;
import com.example.movie.booking.system.strategy.PriceCalculationService;
import com.movie.booking.common.ApiResponse;
import com.movie.booking.common.PaymentRequest;
import com.movie.booking.common.PaymentResponse;
import com.movie.booking.common.enums.BookingEventStatus;
import com.movie.booking.common.enums.BookingStatus;
import com.movie.booking.common.enums.PaymentMethod;
import com.movie.booking.common.enums.PaymentStatus;
import com.movie.booking.common.enums.SeatType;

import tools.jackson.databind.ObjectMapper;

@Service
public class BookingService {
    private final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final ApplicationEventPublisher applicationEventPublisher;

    private static final String INSERT_BOOKING_EVENT_SQL = """
            INSERT INTO booking_events (
                event_id,
                booking_id,
                event_type,
                event_timestamp,
                status,
                payload
            ) VALUES (
                :eventId,
                :bookingId,
                :eventType,
                :eventTimestamp,
                :status,
                :payload
            )
            """;

    private static final String INSERT_SEAT_SQL = """
            INSERT INTO booking_seats (seatId,id,user,status) VALUES (:seatId, :bookingId, :user, :status)
            """;

    private static final String RESET_HOLD_SQL = """
            UPDATE booking_details
            SET status = :status,
            last_update_at = :lastUpdateAt,
            comment = :comment
            held_by= :heldBy
            WHERE status = :currentStatus AND id IN (:ids)
                        """;

    private static final String SELECT_HELD_SEATS_SQL = """
                        SELECT id FROM booking_details
                        WHERE status = :currentStatus
                        AND held_at IS NOT NULL
            AND held_at < NOW() - INTERVAL 30 SECOND;
                        """;

    private static final String UPATE_SEAT_STATUS = """
            UPDATE booking_seats SET status = :status
            WHERE id IN (:bookingIds)
            """;

    private static final String UPDATE_BOOKING_SQL = """
            UPDATE booking_details SET status=:status, last_update_at=:lastUpdateAt,
            comment = :comment,
            payment_id = :paymentId
            WHERE id=:bookingId
                    """;

    private static final String BOOKING_STATUS_SQL = """
            SELECT id, status, held_by, showId from booking_details WHERE id=:bookingId
                    """;
    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final SeatService seatService;
    private final PriceCalculationService priceCalculationService;
    private final ObjectMapper objectMapper;

    public BookingService(NamedParameterJdbcTemplate jdbcTemplate,
            SeatService seatService,
            PriceCalculationService priceCalculationService,
            PaymentRequestPublishService paymentPublishService,
            ApplicationEventPublisher applicationEventPublisher,
            ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.seatService = seatService;
        this.priceCalculationService = priceCalculationService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ApiResponse<?> book(BookingRequest request, String userId) {
        try {
            List<Seat> avalibleSeats = seatService.getAvalibleSeats(request.showId());
            boolean avaliable = allSeatsAvaliable(avalibleSeats, request.seats());
            if (!avaliable) {
                log.info("Requested seats are not avalible for showId " + request.showId());
                return new ApiResponse<>(false, "Requested seats are not avalible for showId " + request.showId(), "");
            }

            seatService.holdSeats(request, userId);
            boolean bookingSeatResult = updateBookingSeats(request.seats(), userId, request.id());
            if (bookingSeatResult) {
                double totalPrice = calculatePrice(avalibleSeats, request.seats());
                sendPaymentRequest(totalPrice, userId, request.id());

                return new ApiResponse<>(true,
                        "Request for creating the ticket is successful with booking Id " + request.id(), "");
            }
            return new ApiResponse<>(false,
                    "Unable to send to payment request for booking Id" + request.id(), "");
        } catch (Exception e) {
            String message = String.format("Unable to book the ticket for booking Id: %s with exception %s",
                    request.id(), e.getMessage());
            log.error(message);
            throw new RuntimeException(message);
        }
    }

    private void sendPaymentRequest(double totalPrice, String userId, String bookingId) {
        PaymentRequest paymentRequest = new PaymentRequest(UUID.randomUUID().toString(),
                totalPrice,
                bookingId,
                userId,
                "INR",
                PaymentMethod.CreditCard,
                Map.of(PaymentMethod.CreditCard, "123-456-567"));

        updateBookingEvent(paymentRequest);
    }

    private void updateBookingEvent(PaymentRequest paymentRequest) {
        BookingEventRequest bookingEventRequest = new BookingEventRequest(UUID.randomUUID().toString(),
                paymentRequest.bookingId(),
                "movie-booked",
                LocalDateTime.now(ZoneOffset.UTC),
                BookingEventStatus.Pending,
                objectMapper.writeValueAsString(paymentRequest));

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("eventId", bookingEventRequest.eventId())
                .addValue("bookingId", bookingEventRequest.bookingId())
                .addValue("eventType", bookingEventRequest.eventType())
                .addValue("eventTimestamp", bookingEventRequest.eventDateTime())
                .addValue("status", BookingEventStatus.Pending.name())
                .addValue("payload", bookingEventRequest.payload());

        jdbcTemplate.update(INSERT_BOOKING_EVENT_SQL, params);

        applicationEventPublisher.publishEvent(new BookingEvent(bookingEventRequest));
    }

    private Double calculatePrice(List<Seat> avalibleSeats, List<Seat> requestedSeats) {
        // TODO : should be replaced by reference data
        Map<SeatType, Double> priceBySeatType = avalibleSeats.stream()
                .filter(seat -> seat.seatType() != null && seat.basePrice() != null)
                .collect(Collectors.toMap(
                        Seat::seatType,
                        Seat::basePrice,
                        (existingPrice, duplicatePrice) -> existingPrice));

        return requestedSeats.stream()
                .map(seat -> priceCalculationService.getStrategy(seat.seatType(),
                        priceBySeatType.get(seat.seatType())))
                .map(st -> st.calculatePrice())
                .mapToDouble(Double::doubleValue)
                .sum();
    }

    private boolean updateBookingSeats(List<Seat> seats, String user, String bookingId) {
        if (seats == null || seats.isEmpty()) {
            return false;
        }
        SqlParameterSource[] batchArgs = new SqlParameterSource[seats.size()];
        for (int i = 0; i < seats.size(); i++) {
            Seat s = seats.get(i);
            batchArgs[i] = new MapSqlParameterSource()
                    .addValue("seatId", s.id())
                    .addValue("bookingId", bookingId)
                    .addValue("user", user)
                    .addValue("status", BookingStatus.Held.name());
        }

        int[] results = jdbcTemplate.batchUpdate(INSERT_SEAT_SQL, batchArgs);
        return results.length == seats.size();
    }

    private boolean allSeatsAvaliable(List<Seat> avalibleSeats, List<Seat> seats) {
        Set<String> availableIds = avalibleSeats.stream()
                .map(Seat::id)
                .collect(Collectors.toSet());

        return seats.stream()
                .allMatch(seat -> availableIds.contains(seat.id()));
    }

    @Transactional
    public void resetAllHoldSeats() {
        try {
            MapSqlParameterSource selectParams = new MapSqlParameterSource()
                    .addValue("currentStatus", BookingStatus.Held.name());

            String[] rowsToUpdate = jdbcTemplate.queryForList(
                    SELECT_HELD_SEATS_SQL,
                    selectParams,
                    String.class).toArray(String[]::new);

            if (rowsToUpdate.length == 0)
                return;

            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("status", BookingStatus.Available.name())
                    .addValue("comment", "Reset due to time out")
                    .addValue("currentStatus", BookingStatus.Held.name())
                    .addValue("ids", String.join(",", rowsToUpdate))
                    .addValue("heldBy", " ")
                    .addValue("lastUpdateAt", Instant.now());

            int count = jdbcTemplate.update(RESET_HOLD_SQL, params);
            if (count <= 0) {
                String message = String.format("Unable to reset the seats");
                throw new RuntimeException(message);
            }
            log.info("all rows reset from hold due to payment failure or timeout ");

            updateSeatStatus(rowsToUpdate, BookingStatus.Timeout);
        } catch (Exception e) {
            String message = String.format("Unable to reset the seats " + e.getMessage());
            throw new RuntimeException(message);
        }
    }

    @Transactional
    public boolean updateBookingStatus(PaymentResponse response) {
        PaymentRequest request = response.transaction().request();
        String bookingId = request.bookingId();
        String userId = request.userId();
        try {
            CurrentBookingStatus currentBookingStatus = getBookingStatus(bookingId).orElse(null);
            if (currentBookingStatus == null) {
                log.info("Unable to fetch current status of booking Id: {}", bookingId);
                return false;
            }

            if (response.status() == PaymentStatus.Success
                    && isHeldBySameUser(bookingId, userId, currentBookingStatus)) {
                updateSeatBookingStatus(response);
            }

            return false;
        } catch (Exception e) {
            String message = String.format("Unable to update booking status for booking Id: %s with errro %s",
                    bookingId, e.getMessage());
            log.info(message);
            throw new RuntimeException(userId);
        }
    }

    private boolean isHeldBySameUser(
            String bookingId,
            String user,
            CurrentBookingStatus currentBookingStatus) {
        return bookingId.equals(currentBookingStatus.bookingId()) &&
                currentBookingStatus.status() == BookingStatus.Held
                && user.equals(currentBookingStatus.user());
    }

    private boolean updateSeatBookingStatus(PaymentResponse response) {
        MapSqlParameterSource parameters = new MapSqlParameterSource()
                .addValue("status",
                        response.status() == PaymentStatus.Success ? BookingStatus.Booked.name()
                                : BookingStatus.Available.name())
                .addValue("bookingId", response.transaction().request().bookingId())
                .addValue("comment", response.message())
                .addValue("paymentId", response.id())
                .addValue("lastUpdateAt", LocalDateTime.now(ZoneOffset.UTC));
        int count = jdbcTemplate.update(UPDATE_BOOKING_SQL, parameters);
        if (count < 0) {
            log.error("Unable to update booking status for booking id: {}",
                    response.transaction().request().bookingId());
            return false;
        }
        updateSeatStatus(new String[] { response.transaction().request().bookingId() }, BookingStatus.Booked);

        applicationEventPublisher.publishEvent(new NotificationEvent(response));

        return true;
    }

    private Optional<CurrentBookingStatus> getBookingStatus(String bookingId) {
        SqlParameterSource params = new MapSqlParameterSource("bookingId", bookingId);
        return jdbcTemplate.query(BOOKING_STATUS_SQL, params, (rs, num) -> new CurrentBookingStatus(
                rs.getString("id"),
                rs.getString("showId"),
                rs.getString("held_by"),
                BookingStatus.valueOf(rs.getString("status"))))
                .stream()
                .findFirst();
    }

    private void updateSeatStatus(String[] rowsToUpdate, BookingStatus status) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("status", status.name())
                .addValue("bookingIds", String.join(",", rowsToUpdate));
        jdbcTemplate.update(UPATE_SEAT_STATUS, params);
    }
}
