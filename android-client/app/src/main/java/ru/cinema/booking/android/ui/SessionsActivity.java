package ru.cinema.booking.android.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import java.time.LocalDate;
import ru.cinema.booking.android.R;
import ru.cinema.booking.android.model.Session;

public class SessionsActivity extends ListScreen {
    private static final String[] SORTS = {
            "Сначала ближайшие", "Сначала поздние", "Сначала дешёвые",
            "Сначала дорогие", "Фильм А–Я", "Фильм Я–А"
    };
    private ItemAdapter<Session> adapter;
    private int page;
    private int totalPages;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Сеансы");
        sort.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, SORTS));
        adapter = new ItemAdapter<>(session -> session.movie.title + " · "
                + session.startTime.replace('T', ' ') + "\n"
                + session.hall + " · " + session.price + " ₽", this::showSession);
        list.setAdapter(adapter);
        findViewById(R.id.apply).setOnClickListener(view -> { page = 0; reload(); });
        findViewById(R.id.previous).setOnClickListener(view -> { if (page > 0) { page--; reload(); } });
        findViewById(R.id.next).setOnClickListener(view -> {
            if (page + 1 < totalPages) { page++; reload(); }
        });
        addVisible(app().isAdmin(), view -> new SessionEditor(this, null, this::reload).open());
        reload();
    }

    @Override protected void reload() {
        String day = date.getText().toString().trim();
        if (!day.isEmpty()) {
            try { LocalDate.parse(day); }
            catch (RuntimeException error) { status.setText("Дата должна быть в виде ГГГГ-ММ-ДД"); return; }
        }
        int option = sort.getSelectedItemPosition();
        String field = option < 2 ? "startTime" : option < 4 ? "price" : "movieTitle";
        String direction = option % 2 == 0 ? "asc" : "desc";
        swipe.setRefreshing(true);
        request(app().client().api().sessions(search.getText().toString().trim(),
                day.isEmpty() ? null : day, page, 20, field, direction), (result, error) -> {
            finishLoading(error);
            if (error != null) return;
            totalPages = result.totalPages;
            adapter.show(result.content);
            status.setText("Найдено: " + result.totalElements + " · страница "
                    + (page + 1) + " из " + Math.max(1, totalPages));
            findViewById(R.id.previous).setEnabled(page > 0);
            findViewById(R.id.next).setEnabled(page + 1 < totalPages);
        });
    }

    private void showSession(Session session) {
        String detail = session.movie.title + "\n" + session.startTime.replace('T', ' ')
                + "\n" + session.hall + "\n" + session.price + " ₽";
        String[] actions = app().isAdmin()
                ? new String[]{"Забронировать", "Изменить", "Удалить"}
                : new String[]{"Забронировать"};
        new AlertDialog.Builder(this).setTitle("Сеанс").setMessage(detail)
                .setItems(actions, (d, which) -> {
                    if (which == 0) {
                        if (app().user() == null) signIn();
                        else new SeatBooking(this, session, this::reload).open();
                    } else if (which == 1) {
                        new SessionEditor(this, session, this::reload).open();
                    } else deleteSession(session);
                }).setNegativeButton("Закрыть", null).show();
    }

    private void deleteSession(Session session) {
        new AlertDialog.Builder(this).setMessage("Удалить сеанс «" + session.movie.title + "»?")
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Удалить", (d, which) -> request(
                        app().client().api().deleteSession(session.id), (unused, error) -> {
                            if (error != null) message(error); else reload();
                        })).show();
    }
}
