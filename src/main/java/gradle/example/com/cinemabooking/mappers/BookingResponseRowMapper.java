package gradle.example.com.cinemabooking.mappers;

import gradle.example.com.cinemabooking.generated.model.BookingResponse;
import gradle.example.com.cinemabooking.generated.model.SeatResponse;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

@Component("bookingResponseRowMapper")
public class BookingResponseRowMapper implements RowMapper<BookingResponse> {
    private final SessionResponseRowMapper sessionMapper;

    public BookingResponseRowMapper(SessionResponseRowMapper sessionMapper) {
        this.sessionMapper = sessionMapper;
    }

    @Override
    public BookingResponse mapRow(ResultSet row, int rowNum) throws SQLException {
        SeatResponse seat = new SeatResponse();
        seat.setId(row.getLong("seat_id"));
        seat.setHallId(row.getLong("seat_hall_id"));
        seat.setRowNumber(row.getInt("row_number"));
        seat.setSeatNumber(row.getInt("seat_number"));

        BookingResponse booking = new BookingResponse();
        booking.setId(row.getLong("booking_id"));
        booking.setBookingTime(row.getObject("booking_time", LocalDateTime.class));
        booking.setSession(sessionMapper.mapRow(row, rowNum));
        booking.setSeat(seat);
        return booking;
    }
}
