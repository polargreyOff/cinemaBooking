package ru.cinema.booking.android;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import ru.cinema.booking.android.model.User;
import ru.cinema.booking.android.net.ApiClient;

public class CinemaApplication extends Application {
    private final ApiClient client = new ApiClient();
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());
    private User user;

    public ApiClient client() { return client; }
    public User user() { return user; }
    public boolean isAdmin() { return user != null && user.isAdmin(); }
    public void setUser(User user) { this.user = user; }
    public void clearSession() { user = null; client.clearSession(); }

    public <T> void run(Job<T> job, Done<T> done) {
        worker.execute(() -> {
            try {
                T result = job.call();
                main.post(() -> done.accept(result, null));
            } catch (Exception error) {
                main.post(() -> done.accept(null, error));
            }
        });
    }

    public interface Job<T> { T call() throws Exception; }
    public interface Done<T> { void accept(T value, Exception error); }
}
