package ru.cinema.booking.android.ui;

import android.app.AlertDialog;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import java.util.List;
import java.util.Map;
import ru.cinema.booking.android.R;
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
            if (seats.isEmpty()) {
                new AlertDialog.Builder(screen).setMessage("В этом зале пока нет мест")
                        .setPositiveButton("Понятно", null).show();
                return;
            }
            showSeatMap(seats);
        });
    }

    private void showSeatMap(List<SeatOption> seats) {
        var view = screen.getLayoutInflater().inflate(R.layout.dialog_seats, null);
        TextView selection = view.findViewById(R.id.seatSelection);
        long available = seats.stream().filter(seat -> seat.available).count();
        selection.setText(available == 0 ? "Свободных мест нет" : "Свободно мест: " + available);

        AlertDialog dialog = new AlertDialog.Builder(screen)
                .setTitle("Выберите место")
                .setView(view)
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Забронировать", null)
                .create();
        dialog.show();
        Button submit = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        submit.setEnabled(false);

        new SeatMap(view.findViewById(R.id.seatGrid)).show(seats, seat -> {
            selection.setText(seat + " · " + session.price + " ₽");
            submit.setEnabled(true);
            submit.setOnClickListener(button -> book(dialog, seat, selection));
        });
    }

    private void book(AlertDialog dialog, SeatOption seat, TextView selection) {
        Button submit = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        Button cancel = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
        dialog.findViewById(R.id.seatGrid).setVisibility(View.INVISIBLE);
        submit.setEnabled(false);
        cancel.setEnabled(false);
        dialog.setCancelable(false);
        selection.setText("Место " + seat.seatNumber + ", ряд " + seat.rowNumber + " · бронируем…");
        screen.request(screen.app().client().api().book(Map.of("sessionId", session.id,
                "seatId", seat.id)), (booking, error) -> {
            dialog.dismiss();
            if (error != null) {
                screen.message(error);
                open();
                return;
            }
            new AlertDialog.Builder(screen).setTitle("Место забронировано")
                    .setMessage(session.movie.title + "\n" + seat + " · " + session.price + " ₽")
                    .setPositiveButton("Хорошо", null).show();
            afterBooking.run();
        });
    }
}
