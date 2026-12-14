package ru.cinema.booking.android.ui;

import android.app.AlertDialog;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import ru.cinema.booking.android.model.Hall;
import ru.cinema.booking.android.model.Movie;
import ru.cinema.booking.android.model.Session;
import ru.cinema.booking.android.net.ApiResult;

public class SessionEditor {
    private final BaseActivity screen;
    private final Session current;
    private final Runnable afterSave;
    private LocalDate startDate;
    private LocalTime startTime;

    public SessionEditor(BaseActivity screen, Session current, Runnable afterSave) {
        this.screen = screen;
        this.current = current;
        this.afterSave = afterSave;
        if (current != null) {
            LocalDateTime start = LocalDateTime.parse(current.startTime);
            startDate = start.toLocalDate();
            startTime = start.toLocalTime();
        }
    }

    public void open() {
        screen.app().run(() -> new Options(
                ApiResult.get(screen.app().client().api().movies()),
                ApiResult.get(screen.app().client().api().halls())), (options, error) -> {
            if (error != null) { screen.message(error); return; }
            showForm(options);
        });
    }

    private void showForm(Options options) {
        if (options.movies.isEmpty() || options.halls.isEmpty()) {
            screen.message(new IllegalArgumentException("Сначала добавьте фильм и зал"));
            return;
        }
        LinearLayout form = FormFields.layout(screen);
        Spinner movies = FormFields.choices(form, options.movies);
        Spinner halls = FormFields.choices(form, options.halls);
        addStartFields(form);
        EditText price = FormFields.number(form, "Цена, ₽", current == null ? 0 : current.price);
        if (current != null) {
            for (int i = 0; i < options.movies.size(); i++)
                if (options.movies.get(i).id == current.movie.id) movies.setSelection(i);
            for (int i = 0; i < options.halls.size(); i++)
                if (options.halls.get(i).id == current.hall.id) halls.setSelection(i);
        }
        AlertDialog dialog = new AlertDialog.Builder(screen)
                .setTitle(current == null ? "Новый сеанс" : "Изменить сеанс")
                .setView(form).setNegativeButton("Отмена", null)
                .setPositiveButton("Сохранить", null).create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> save(dialog, movies, halls, price)));
        dialog.show();
    }

    private void addStartFields(LinearLayout form) {
        Button date = new Button(screen);
        date.setAllCaps(false);
        date.setText(startDate == null ? "Выбрать дату" : "Дата: " + startDate.format(DateTimePickers.DATE));
        date.setOnClickListener(view -> DateTimePickers.date(screen,
                startDate == null ? LocalDate.now() : startDate, selected -> {
                    startDate = selected;
                    date.setText("Дата: " + selected.format(DateTimePickers.DATE));
                }));
        form.addView(date);

        Button time = new Button(screen);
        time.setAllCaps(false);
        time.setText(startTime == null ? "Выбрать время" : "Время: " + startTime.format(DateTimePickers.TIME));
        time.setOnClickListener(view -> DateTimePickers.time(screen,
                startTime == null ? LocalTime.now() : startTime, selected -> {
                    startTime = selected;
                    time.setText("Время: " + selected.format(DateTimePickers.TIME));
                }));
        form.addView(time);
    }

    private void save(AlertDialog dialog, Spinner movies, Spinner halls, EditText price) {
        try {
            if (startDate == null || startTime == null) {
                throw new IllegalArgumentException("Выберите дату и время начала сеанса");
            }
            Movie movie = (Movie) movies.getSelectedItem();
            Hall hall = (Hall) halls.getSelectedItem();
            Map<String, Object> values = Map.of("movieId", movie.id, "hallId", hall.id,
                    "startTime", LocalDateTime.of(startDate, startTime).toString(),
                    "price", FormFields.positive(price));
            screen.request(current == null ? screen.app().client().api().createSession(values)
                    : screen.app().client().api().updateSession(current.id, values), (saved, error) -> {
                if (error != null) { screen.message(error); return; }
                dialog.dismiss();
                afterSave.run();
            });
        } catch (IllegalArgumentException error) {
            screen.message(error);
        }
    }

    private record Options(List<Movie> movies, List<Hall> halls) {}
}
