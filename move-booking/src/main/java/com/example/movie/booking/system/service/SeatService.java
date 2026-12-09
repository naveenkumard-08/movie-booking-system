package com.example.movie.booking.system.service;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.movie.booking.system.model.BookingRequest;
import com.example.movie.booking.system.model.Seat;
import com.movie.booking.common.enums.BookingStatus;
import com.movie.booking.common.enums.SeatType;

@Service
public class SeatService {
    private final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public SeatService(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final String AVALIABLE_SEATS_SQL = """
            SELECT s.id, s.name, s.seat_type, s.base_price
            FROM seat s
            WHERE NOT EXISTS (
                SELECT 1
                FROM booking_seats bs
                JOIN booking_details bd ON bs.Id = bd.Id
                WHERE bs.seatId = s.id
                  AND bd.status IN ('Held', 'Cancelled')
                  AND bd.showId=:showId)
                        """;

    private static final String HELD_QUERY_SQL = """
                INSERT INTO booking.booking_details
            (id, status, held_by, held_at, last_update_at, showId)
            VALUES
            (:id, 'Held', :heldBy, :heldAt, :lastUpdateAt, :showId);
                """;

    @Transactional()
    public List<Seat> getAvalibleSeats(int showId) {
        SqlParameterSource params = new MapSqlParameterSource("showId", showId);
        try {
            return jdbcTemplate.query(AVALIABLE_SEATS_SQL, params, (rs, num) -> new Seat(
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getDouble("base_price"),
                    SeatType.valueOf(rs.getString("seat_type"))));

        } catch (Exception e) {
            String message = String.format("Error in getting seats for show id {} with error{}", showId,
                    e.getMessage());
            log.error(message);
            throw new RuntimeException(message);
        }
    }

    public void holdSeats(BookingRequest request, String userId) {
        MapSqlParameterSource parameters = new MapSqlParameterSource()
                .addValue("id", request.id())
                .addValue("status", BookingStatus.Held.name())
                .addValue("heldBy", userId)
                .addValue("heldAt", Instant.now())
                .addValue("lastUpdateAt", Instant.now())
                .addValue("showId", request.showId());

        jdbcTemplate.update(HELD_QUERY_SQL, parameters);
    }
}
