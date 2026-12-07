package gradle.example.com.cinemabooking.mappers;

import gradle.example.com.cinemabooking.generated.model.HallResponse;
import gradle.example.com.cinemabooking.generated.model.MovieResponse;
import gradle.example.com.cinemabooking.generated.model.SessionResponse;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

@Component("sessionResponseRowMapper")
public class SessionResponseRowMapper implements RowMapper<SessionResponse> {
    @Override
    public SessionResponse mapRow(ResultSet row, int rowNum) throws SQLException {
        MovieResponse movie = new MovieResponse();
        movie.setId(row.getLong("movie_id"));
        movie.setTitle(row.getString("movie_title"));
        movie.setDuration(row.getInt("movie_duration"));
        movie.setAgeRating(row.getString("movie_age_rating"));
        movie.setDescription(row.getString("movie_description"));

        HallResponse hall = new HallResponse();
        hall.setId(row.getLong("hall_id"));
        hall.setNumber(row.getInt("hall_number"));

        LocalDateTime startTime = row.getObject("start_time", LocalDateTime.class);
        SessionResponse session = new SessionResponse();
        session.setId(row.getLong("session_id"));
        session.setMovie(movie);
        session.setHall(hall);
        session.setStartTime(startTime);
        session.setEndTime(startTime.plusMinutes(movie.getDuration()));
        session.setPrice(row.getInt("price"));
        return session;
    }
}
