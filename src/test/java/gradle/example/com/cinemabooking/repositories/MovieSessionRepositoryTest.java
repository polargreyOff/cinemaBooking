package gradle.example.com.cinemabooking.repositories;

import gradle.example.com.cinemabooking.models.MovieSession;
import gradle.example.com.cinemabooking.generated.model.SessionResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class MovieSessionRepositoryTest {
    @Autowired
    private MovieSessionRepository repository;

    @Test
    void readsSessionTableColumns() {
        MovieSession session = repository.findAll().getFirst();
        assertNotNull(session.getId());
        assertNotNull(session.getMovieId());
        assertNotNull(session.getHallId());
        assertNotNull(session.getStartTime());
        assertNotNull(session.getPrice());
    }

    @Test
    void filtersByHallIdWithoutJoiningOtherTables() {
        MovieSession session = repository.findAll().getFirst();
        assertTrue(repository.findByHallId(session.getHallId()).stream()
                .anyMatch(item -> item.getId().equals(session.getId())));
        assertEquals(session.getMovieId(), repository.findById(session.getId()).orElseThrow().getMovieId());
    }

    @Test
    void readsFilteredAndSortedSessionPageWithJoinedDetails() {
        LocalDateTime dayStart = LocalDate.of(1970, 1, 1).atStartOfDay();
        LocalDateTime dayEnd = dayStart.plusDays(1);
        List<SessionResponse> page = repository.findSessionResponses(
                "", false, dayStart, dayEnd, "price", "desc", 2, 0);

        assertEquals(2, page.size());
        assertTrue(page.get(0).getPrice() >= page.get(1).getPrice());
        assertNotNull(page.getFirst().getMovie().getTitle());
        assertNotNull(page.getFirst().getHall().getNumber());
        assertEquals(page.getFirst().getStartTime().plusMinutes(page.getFirst().getMovie().getDuration()),
                page.getFirst().getEndTime());

        SessionResponse first = page.getFirst();
        String titleFragment = first.getMovie().getTitle().substring(0, 2).toLowerCase(Locale.ROOT);
        LocalDate date = first.getStartTime().toLocalDate();
        List<SessionResponse> filtered = repository.findSessionResponses(
                titleFragment, true, date.atStartOfDay(), date.plusDays(1).atStartOfDay(),
                "startTime", "asc", 100, 0);
        assertTrue(filtered.stream().anyMatch(item -> item.getId().equals(first.getId())));
        assertEquals(filtered.size(), repository.countSessionResponses(
                titleFragment, true, date.atStartOfDay(), date.plusDays(1).atStartOfDay()));

        List<SessionResponse> byTitle = repository.findSessionResponses(
                "", false, dayStart, dayEnd, "movieTitle", "asc", 100, 0);
        for (int i = 1; i < byTitle.size(); i++) {
            assertTrue(byTitle.get(i - 1).getMovie().getTitle().compareToIgnoreCase(
                    byTitle.get(i).getMovie().getTitle()) <= 0);
        }
    }
}
