package ru.cinema.booking.android.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import ru.cinema.booking.android.R;

public class MainActivity extends BaseActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        TextView welcome = findViewById(R.id.welcome);
        welcome.setText(app().user() == null ? "Каталог кинотеатра" : "Здравствуйте, " + app().user().name);
        open(R.id.sessions, SessionsActivity.class);
        open(R.id.movies, MoviesActivity.class);
        if (app().isAdmin()) {
            open(R.id.halls, HallsActivity.class);
            open(R.id.statistics, StatisticsActivity.class);
        } else {
            findViewById(R.id.halls).setVisibility(View.GONE);
            findViewById(R.id.statistics).setVisibility(View.GONE);
        }
        findViewById(R.id.bookings).setVisibility(app().user() == null ? View.GONE : View.VISIBLE);
        open(R.id.bookings, BookingsActivity.class);
        findViewById(R.id.signOut).setOnClickListener(view -> logout());
    }

    private void open(int buttonId, Class<?> screen) {
        findViewById(buttonId).setOnClickListener(view -> startActivity(new Intent(this, screen)));
    }

    private void logout() {
        if (app().user() == null) { signIn(); return; }
        request(app().client().api().logout(), (ignored, error) -> {
            app().clearSession();
            signIn();
        });
    }
}
