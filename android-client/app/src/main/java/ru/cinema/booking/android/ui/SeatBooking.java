package ru.cinema.booking.android.ui;

import android.app.AlertDialog;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import ru.cinema.booking.android.model.SeatOption;
import ru.cinema.booking.android.model.Session;

public class SeatBooking {
    private final BaseActivity screen;
    private final Session session;
    private final Runnable afterBooking;

    public SeatBooking(BaseActivity screen, Session session, Runnable afterBooking) {
        this.screen = screen;
        this.session = session;
        this.afterBooking = afterBooking;
    }

    public void open() {
        screen.request(screen.app().client().api().seats(session.id), (seats, error) -> {
            if (error != null) { screen.message(error); return; }
            List<SeatOption> free = new ArrayList<>();
            for (SeatOption seat : seats) if (seat.available) free.add(seat);
            if (free.isEmpty()) {
                new AlertDialog.Builder(screen).setMessage("Свободных мест нет")
                        .setPositiveButton("Понятно", null).show();
                return;
            }
            String[] labels = free.stream().map(SeatOption::toString).toArray(String[]::new);
            new AlertDialog.Builder(screen).setTitle("Выберите место")
                    .setItems(labels, (dialog, index) -> confirm(free.get(index))).show();
        });
    }

    private void confirm(SeatOption seat) {
        new AlertDialog.Builder(screen).setMessage(session.movie.title + "\n" + seat + "\n"
                        + session.price + " ₽")
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Забронировать", (dialog, which) -> screen.request(
                        screen.app().client().api().book(Map.of("sessionId", session.id,
                                "seatId", seat.id)), (booking, error) -> {
                            if (error != null) screen.message(error);
                            else {
                                new AlertDialog.Builder(screen).setMessage("Место забронировано")
                                        .setPositiveButton("Хорошо", null).show();
                                afterBooking.run();
                            }
                        })).show();
    }
}
