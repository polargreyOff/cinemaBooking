package ru.cinema.booking.android.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import ru.cinema.booking.android.model.Booking;

public class BookingsActivity extends ListScreen {
    private ItemAdapter<Booking> adapter;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (app().user() == null) { signIn(); return; }
        title("Мои бронирования");
        hideFilters();
        hidePaging();
        addVisible(false, null);
        adapter = new ItemAdapter<>(booking -> booking.session.movie.title + " · "
                + booking.session.startTime.replace('T', ' ') + "\n"
                + booking.session.hall + " · " + booking.seat, this::showBooking);
        list.setAdapter(adapter);
        reload();
    }

    @Override protected void reload() {
        swipe.setRefreshing(true);
        request(app().client().api().myBookings(), (bookings, error) -> {
            finishLoading(error);
            if (error == null) {
                adapter.show(bookings);
                status.setText("Бронирований: " + bookings.size());
            }
        });
    }

    private void showBooking(Booking booking) {
        new AlertDialog.Builder(this).setTitle(booking.session.movie.title)
                .setMessage(booking.session.startTime.replace('T', ' ') + "\n"
                        + booking.session.hall + " · " + booking.seat)
                .setNegativeButton("Закрыть", null)
                .setPositiveButton("Отменить бронирование", (d, which) -> cancel(booking))
                .show();
    }

    private void cancel(Booking booking) {
        new AlertDialog.Builder(this).setMessage("Отменить это бронирование?")
                .setNegativeButton("Нет", null)
                .setPositiveButton("Да", (d, which) -> request(
                        app().client().api().cancelBooking(booking.id), (unused, error) -> {
                            if (error != null) message(error); else reload();
                        })).show();
    }
}
