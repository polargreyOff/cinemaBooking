package ru.cinema.booking.android.net;

import java.io.IOException;
import retrofit2.Call;
import retrofit2.Response;

public final class ApiResult {
    private ApiResult() {}

    public static <T> T get(Call<T> call) throws IOException {
        Response<T> response = call.execute();
        if (response.isSuccessful()) return response.body();
        String message = switch (response.code()) {
            case 400 -> "Проверьте введённые данные";
            case 401 -> "Неверный логин или пароль. Войдите снова";
            case 403 -> "Недостаточно прав или истекла сессия";
            case 404 -> "Запись не найдена";
            case 409 -> "Конфликт данных. Обновите список";
            default -> "Ошибка сервера: HTTP " + response.code();
        };
        throw new IOException(message);
    }
}
