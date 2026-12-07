package ru.cinema.booking.android.ui;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import ru.cinema.booking.android.model.Movie;
import ru.cinema.booking.android.model.Session;

public final class StatisticsText {
    private StatisticsText() {}

    public static String build(List<Movie> movies, List<Session> sessions) {
        long priceSum = 0;
        Map<String, Integer> byMovie = new LinkedHashMap<>();
        Map<String, Integer> byHall = new LinkedHashMap<>();
        for (Session session : sessions) {
            priceSum += session.price;
            byMovie.merge(session.movie.title, 1, Integer::sum);
            byHall.merge(session.hall.toString(), 1, Integer::sum);
        }
        StringBuilder text = new StringBuilder("Статистика\n\nФильмов: ")
                .append(movies.size()).append("\nСеансов: ").append(sessions.size());
        if (!sessions.isEmpty()) text.append("\nСредняя цена: ")
                .append(priceSum / sessions.size()).append(" ₽");
        text.append("\n\nПо фильмам:\n");
        for (var entry : byMovie.entrySet()) text.append(entry.getKey())
                .append(": ").append(entry.getValue()).append('\n');
        text.append("\nПо залам:\n");
        for (var entry : byHall.entrySet()) text.append(entry.getKey())
                .append(": ").append(entry.getValue()).append('\n');
        return text.toString();
    }
}
