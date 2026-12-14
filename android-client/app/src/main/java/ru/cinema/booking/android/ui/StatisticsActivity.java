package ru.cinema.booking.android.ui;

import android.os.Bundle;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import ru.cinema.booking.android.model.Movie;
import ru.cinema.booking.android.model.Session;
import ru.cinema.booking.android.model.SessionPage;
import ru.cinema.booking.android.net.ApiResult;

public class StatisticsActivity extends BaseActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!app().isAdmin()) {
            finish();
            return;
        }
        TextView output = new TextView(this);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        output.setPadding(pad, pad, pad, pad);
        output.setTextSize(17);
        output.setText("Загрузка статистики…");
        ScrollView scroll = new ScrollView(this);
        scroll.addView(output);
        setContentView(scroll);
        app().run(() -> {
            List<Movie> movies = ApiResult.get(app().client().api().movies());
            List<Session> sessions = new ArrayList<>();
            int page = 0;
            int total;
            do {
                SessionPage response = ApiResult.get(app().client().api().sessions(
                        null, null, page++, 100, "startTime", "asc"));
                sessions.addAll(response.content);
                total = response.totalPages;
            } while (page < total);
            return StatisticsText.build(movies, sessions);
        }, (text, error) -> output.setText(error == null ? text : error.getMessage()));
    }
}
