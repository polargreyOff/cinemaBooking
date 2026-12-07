package ru.cinema.booking.android.ui;

import android.app.AlertDialog;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import java.time.LocalDateTime;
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

    public SessionEditor(BaseActivity screen, Session current, Runnable afterSave) {
        this.screen = screen;
        this.current = current;
        this.afterSave = afterSave;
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
        EditText start = FormFields.text(form, "Начало: ГГГГ-ММ-ДДTЧЧ:ММ",
                current == null ? "" : current.startTime.substring(0, 16));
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
                .setOnClickListener(view -> save(dialog, movies, halls, start, price)));
        dialog.show();
    }

    private void save(AlertDialog dialog, Spinner movies, Spinner halls, EditText start, EditText price) {
        try {
            String time = FormFields.required(start);
            LocalDateTime.parse(time);
            Movie movie = (Movie) movies.getSelectedItem();
            Hall hall = (Hall) halls.getSelectedItem();
            Map<String, Object> values = Map.of("movieId", movie.id, "hallId", hall.id,
                    "startTime", time, "price", FormFields.positive(price));
            screen.request(current == null ? screen.app().client().api().createSession(values)
                    : screen.app().client().api().updateSession(current.id, values), (saved, error) -> {
                if (error != null) { screen.message(error); return; }
                dialog.dismiss();
                afterSave.run();
            });
        } catch (RuntimeException error) {
            screen.message(new IllegalArgumentException("Проверьте начало сеанса и цену"));
        }
    }

    private record Options(List<Movie> movies, List<Hall> halls) {}
}
