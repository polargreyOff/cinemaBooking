package ru.cinema.booking.android.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import ru.cinema.booking.android.R;
import ru.cinema.booking.android.model.Movie;

public class MoviesActivity extends ListScreen {
    private final List<Movie> all = new ArrayList<>();
    private final List<Movie> visible = new ArrayList<>();
    private ItemAdapter<Movie> adapter;
    private final ActivityResultLauncher<Intent> saveCsv = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() != RESULT_OK || result.getData() == null) return;
                var uri = result.getData().getData();
                List<Movie> snapshot = new ArrayList<>(visible);
                app().run(() -> {
                    try (var writer = new OutputStreamWriter(
                            getContentResolver().openOutputStream(uri), StandardCharsets.UTF_8)) {
                        writer.write("id;название;длительность;возраст;описание\n");
                        for (Movie movie : snapshot) writer.write(movie.id + ";" + csv(movie.title) + ";"
                                + movie.duration + ";" + csv(movie.ageRating) + ";"
                                + csv(movie.description) + "\n");
                    }
                    return null;
                }, (unused, error) -> status.setText(error == null ? "CSV сохранён" : error.getMessage()));
            });

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        title("Фильмы");
        date.setVisibility(View.GONE);
        sort.setVisibility(View.GONE);
        hidePaging();
        adapter = new ItemAdapter<>(movie -> movie.title + " · " + movie.duration + " мин · "
                + movie.ageRating, this::showMovie);
        list.setAdapter(adapter);
        addVisible(app().isAdmin(), view -> editMovie(null));
        View export = findViewById(R.id.export);
        export.setVisibility(View.VISIBLE);
        export.setOnClickListener(view -> {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT)
                    .addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("text/csv")
                    .putExtra(Intent.EXTRA_TITLE, "movies.csv");
            saveCsv.launch(intent);
        });
        reload();
    }

    @Override protected void reload() {
        swipe.setRefreshing(true);
        request(app().client().api().movies(), (movies, error) -> {
            finishLoading(error);
            if (error != null) return;
            all.clear();
            all.addAll(movies);
            filter();
        });
    }

    private void filter() {
        String query = search.getText().toString().trim().toLowerCase();
        visible.clear();
        for (Movie movie : all) if (movie.title.toLowerCase().contains(query)) visible.add(movie);
        visible.sort(Comparator.comparing(movie -> movie.title.toLowerCase()));
        adapter.show(visible);
        status.setText("Найдено: " + visible.size());
    }

    private void showMovie(Movie movie) {
        String detail = movie.duration + " мин · " + movie.ageRating + "\n\n" + movie.description;
        AlertDialog.Builder dialog = new AlertDialog.Builder(this).setTitle(movie.title).setMessage(detail)
                .setNegativeButton("Закрыть", null);
        if (app().isAdmin()) dialog.setNeutralButton("Удалить", (d, which) -> deleteMovie(movie))
                .setPositiveButton("Изменить", (d, which) -> editMovie(movie));
        dialog.show();
    }

    private void editMovie(Movie movie) {
        LinearLayout form = FormFields.layout(this);
        EditText title = FormFields.text(form, "Название", movie == null ? "" : movie.title);
        EditText duration = FormFields.number(form, "Длительность, мин", movie == null ? 0 : movie.duration);
        EditText rating = FormFields.text(form, "Возрастной рейтинг", movie == null ? "" : movie.ageRating);
        EditText description = FormFields.text(form, "Описание", movie == null ? "" : movie.description);
        description.setSingleLine(false);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(movie == null ? "Новый фильм" : "Изменить фильм")
                .setView(form).setNegativeButton("Отмена", null)
                .setPositiveButton("Сохранить", null).create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            try {
                Map<String, Object> values = Map.of("title", FormFields.required(title),
                        "duration", FormFields.positive(duration), "age_rating", FormFields.required(rating),
                        "description", FormFields.required(description));
                request(movie == null ? app().client().api().createMovie(values)
                        : app().client().api().updateMovie(movie.id, values), (saved, error) -> {
                    if (error != null) { message(error); return; }
                    dialog.dismiss();
                    reload();
                });
            } catch (IllegalArgumentException error) { message(error); }
        }));
        dialog.show();
    }

    private void deleteMovie(Movie movie) {
        new AlertDialog.Builder(this).setMessage("Удалить «" + movie.title + "»?")
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Удалить", (d, which) -> request(
                        app().client().api().deleteMovie(movie.id), (unused, error) -> {
                            if (error != null) message(error); else reload();
                        })).show();
    }

    private static String csv(String text) {
        return "\"" + (text == null ? "" : text).replace("\"", "\"\"") + "\"";
    }
}
