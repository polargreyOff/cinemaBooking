package gradle.example.com.cinemabooking.repositories;

import gradle.example.com.cinemabooking.generated.model.BookingResponse;
import gradle.example.com.cinemabooking.models.Booking;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends ListCrudRepository<Booking, Long> {
    String BOOKING_SELECT = """
            SELECT b.id AS booking_id, b.booking_time,
                   se.id AS seat_id, se.hall_id AS seat_hall_id, se.row_number, se.seat_number,
                   s.id AS session_id, s.start_time, s.price,
                   m.id AS movie_id, m.title AS movie_title, m.duration AS movie_duration,
                   m.age_rating AS movie_age_rating, m.description AS movie_description,
                   h.id AS hall_id, h.number AS hall_number
            FROM booking b
            JOIN seat se ON se.id = b.seat_id
            JOIN session s ON s.id = b.session_id
            JOIN movie m ON m.id = s.movie_id
            JOIN hall h ON h.id = s.hall_id
            """;

    @Query(value = BOOKING_SELECT + " WHERE b.id = :bookingId", rowMapperRef = "bookingResponseRowMapper")
    Optional<BookingResponse> findBookingResponseById(Long bookingId);

    @Query(value = BOOKING_SELECT + " WHERE b.user_id = :userId ORDER BY b.booking_time DESC, b.id DESC",
            rowMapperRef = "bookingResponseRowMapper")
    List<BookingResponse> findBookingResponsesByUserId(Long userId);

    List<Booking> findAllBySessionId(Long sessionId);

    boolean existsBySessionIdAndSeatId(Long sessionId, Long seatId);

    long countBySessionId(Long sessionId);

    default Long save(Long sessionId, Long seatId, Long userId) {
        return save(new Booking(null, userId, sessionId, seatId, null)).getId();
    }
}
