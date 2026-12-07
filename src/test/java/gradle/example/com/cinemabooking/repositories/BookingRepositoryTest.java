package gradle.example.com.cinemabooking.repositories;

import gradle.example.com.cinemabooking.generated.model.BookingResponse;
import gradle.example.com.cinemabooking.models.Booking;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class BookingRepositoryTest {
    @Autowired
    private BookingRepository repository;

    @Test
    void readsBookingsWithSessionAndSeatInOneQuery() {
        Booking booking = repository.findAll().getFirst();
        BookingResponse response = repository.findBookingResponseById(booking.getId()).orElseThrow();
        List<BookingResponse> mine = repository.findBookingResponsesByUserId(booking.getUserId());

        assertEquals(booking.getId(), response.getId());
        assertEquals(booking.getSessionId(), response.getSession().getId());
        assertEquals(booking.getSeatId(), response.getSeat().getId());
        assertNotNull(response.getSession().getMovie().getTitle());
        assertNotNull(response.getSession().getHall().getNumber());
        assertTrue(mine.stream().anyMatch(item -> item.getId().equals(booking.getId())));
        for (int i = 1; i < mine.size(); i++) {
            assertTrue(!mine.get(i - 1).getBookingTime().isBefore(mine.get(i).getBookingTime()));
        }
    }
}
