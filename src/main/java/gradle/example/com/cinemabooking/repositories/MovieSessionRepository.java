package gradle.example.com.cinemabooking.repositories;

import gradle.example.com.cinemabooking.generated.model.SessionResponse;
import gradle.example.com.cinemabooking.models.MovieSession;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface MovieSessionRepository extends ListCrudRepository<MovieSession, Long> {
    String SESSION_FROM = """
            FROM session s
            JOIN movie m ON m.id = s.movie_id
            JOIN hall h ON h.id = s.hall_id
            WHERE POSITION(:movieTitle IN LOWER(m.title)) > 0
              AND (:filterDate = false OR (s.start_time >= :dayStart AND s.start_time < :dayEnd))
            """;

    @Query(value = """
            SELECT s.id AS session_id, s.start_time, s.price,
                   m.id AS movie_id, m.title AS movie_title, m.duration AS movie_duration,
                   m.age_rating AS movie_age_rating, m.description AS movie_description,
                   h.id AS hall_id, h.number AS hall_number
            """ + SESSION_FROM + """
            ORDER BY
              CASE WHEN :sort = 'price' AND :direction = 'asc' THEN s.price END ASC,
              CASE WHEN :sort = 'price' AND :direction = 'desc' THEN s.price END DESC,
              CASE WHEN :sort = 'movieTitle' AND :direction = 'asc' THEN LOWER(m.title) END ASC,
              CASE WHEN :sort = 'movieTitle' AND :direction = 'desc' THEN LOWER(m.title) END DESC,
              CASE WHEN :sort = 'startTime' AND :direction = 'asc' THEN s.start_time END ASC,
              CASE WHEN :sort = 'startTime' AND :direction = 'desc' THEN s.start_time END DESC,
              s.id ASC
            LIMIT :pageSize OFFSET :offset
            """, rowMapperRef = "sessionResponseRowMapper")
    List<SessionResponse> findSessionResponses(
            String movieTitle, boolean filterDate, LocalDateTime dayStart, LocalDateTime dayEnd,
            String sort, String direction, int pageSize, long offset);

    @Query("SELECT COUNT(*) " + SESSION_FROM)
    long countSessionResponses(String movieTitle, boolean filterDate, LocalDateTime dayStart, LocalDateTime dayEnd);

    List<MovieSession> findByHallId(Long hallId);

    default Long save(Long movieId, Long hallId, LocalDateTime startTime, Integer price) {
        return save(new MovieSession(null, movieId, hallId, startTime, price)).getId();
    }

    default MovieSession patch(MovieSession request) {
        return save(request);
    }
}
