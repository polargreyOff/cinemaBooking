package ru.cinema.booking.android.ui;

import android.content.Intent;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import ru.cinema.booking.android.CinemaApplication;
import ru.cinema.booking.android.net.ApiResult;
import retrofit2.Call;

public abstract class BaseActivity extends AppCompatActivity {
    protected CinemaApplication app() { return (CinemaApplication) getApplication(); }

    protected <T> void request(Call<T> call, CinemaApplication.Done<T> done) {
        app().run(() -> ApiResult.get(call), done);
    }

    protected void message(Exception error) {
        Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show();
    }

    protected void signIn() {
        startActivity(new Intent(this, LoginActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }
}
