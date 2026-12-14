package ru.cinema.booking.android.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import ru.cinema.booking.android.R;
import ru.cinema.booking.android.model.Session;

public class SessionsActivity extends ListScreen {
    private static final String FILTER_DATE = "filterDate";
    private static final DateTimeFormatter SHOWTIME = DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm");
    private static final String[] SORTS = {
            "Сначала ближайшие", "Сначала поздние", "Сначала дешёвые",
            "Сначала дорогие", "Фильм А–Я", "Фильм Я–А"
    };
    private ItemAdapter<Session> adapter;
    private LocalDate filterDate;
    private int page;
    private int totalPages;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Сеансы");
        if (state != null && state.containsKey(FILTER_DATE)) {
            filterDate = LocalDate.ofEpochDay(state.getLong(FILTER_DATE));
        }
        findViewById(R.id.dateFilter).setVisibility(View.VISIBLE);
        findViewById(R.id.date).setOnClickListener(view -> DateTimePickers.date(this,
                filterDate == null ? LocalDate.now() : filterDate, this::applyDateFilter));
        findViewById(R.id.clearDate).setOnClickListener(view -> applyDateFilter(null));
        showDateFilter();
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

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        if (filterDate != null) state.putLong(FILTER_DATE, filterDate.toEpochDay());
    }

    private void applyDateFilter(LocalDate selected) {
        filterDate = selected;
        page = 0;
        showDateFilter();
        reload();
    }

    private void showDateFilter() {
        Button date = findViewById(R.id.date);
        date.setText(filterDate == null ? "Выбрать дату" : filterDate.format(DateTimePickers.DATE));
        findViewById(R.id.clearDate).setVisibility(filterDate == null ? View.GONE : View.VISIBLE);
    }

    @Override protected void reload() {
        int option = sort.getSelectedItemPosition();
        String field = option < 2 ? "startTime" : option < 4 ? "price" : "movieTitle";
        String direction = option % 2 == 0 ? "asc" : "desc";
        swipe.setRefreshing(true);
        request(app().client().api().sessions(search.getText().toString().trim(),
                filterDate == null ? null : filterDate.toString(), page, 20, field, direction), (result, error) -> {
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
        var card = getLayoutInflater().inflate(R.layout.dialog_session, null);
        TextView movie = card.findViewById(R.id.sessionMovie);
        TextView details = card.findViewById(R.id.sessionDetails);
        LocalDateTime start = LocalDateTime.parse(session.startTime);
        movie.setText(session.movie.title);
        details.setText(start.format(SHOWTIME) + "\n"
                + session.hall + " · " + session.price + " ₽");

        var builder = new AlertDialog.Builder(this).setView(card).setNegativeButton("Закрыть", null);
        if (canBook(start)) {
            builder.setPositiveButton("Забронировать", (dialog, which) -> {
                if (!canBook(start)) {
                    Toast.makeText(this, "Сеанс уже начался", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (app().user() == null) signIn();
                else new SeatBooking(this, session, this::reload).open();
            });
        }
        AlertDialog dialog = builder.create();
        if (app().isAdmin()) {
            View manage = card.findViewById(R.id.manageSession);
            manage.setVisibility(View.VISIBLE);
            manage.setOnClickListener(view -> {
                dialog.dismiss();
                manageSession(session);
            });
        }
        dialog.show();
    }

    private boolean canBook(LocalDateTime start) {
        // Бэкенд в Docker сравнивает время сеанса с часами в UTC.
        return start.isAfter(LocalDateTime.now(ZoneOffset.UTC));
    }

    private void manageSession(Session session) {
        new AlertDialog.Builder(this).setTitle(session.movie.title)
                .setItems(new String[]{"Изменить", "Удалить"}, (dialog, choice) -> {
                    if (choice == 0) new SessionEditor(this, session, this::reload).open();
                    else deleteSession(session);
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
