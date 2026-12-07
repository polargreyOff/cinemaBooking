package ru.cinema.booking.android.net;

import java.util.UUID;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import ru.cinema.booking.android.BuildConfig;

public class ApiClient {
    private final SessionCookies cookies = new SessionCookies();
    private final CinemaApi api;

    public ApiClient() {
        OkHttpClient http = new OkHttpClient.Builder()
                .cookieJar(cookies)
                .addInterceptor(chain -> {
                    Request.Builder request = chain.request().newBuilder()
                            .header("X-Correlation-ID", UUID.randomUUID().toString());
                    String token = cookies.csrfToken();
                    if (token != null) request.header("X-XSRF-TOKEN", token);
                    return chain.proceed(request.build());
                }).build();
        api = new Retrofit.Builder().baseUrl(BuildConfig.API_BASE_URL)
                .client(http).addConverterFactory(GsonConverterFactory.create())
                .build().create(CinemaApi.class);
    }

    public CinemaApi api() { return api; }
    public void clearSession() { cookies.clear(); }
}
