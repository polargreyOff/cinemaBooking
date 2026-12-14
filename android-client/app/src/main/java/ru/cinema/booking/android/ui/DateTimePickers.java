package ru.cinema.booking.android.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

final class DateTimePickers {
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private DateTimePickers() {}

    static void date(Context context, LocalDate initial, Consumer<LocalDate> onSelect) {
        new DatePickerDialog(context, (view, year, month, day) ->
                onSelect.accept(LocalDate.of(year, month + 1, day)),
                initial.getYear(), initial.getMonthValue() - 1, initial.getDayOfMonth()).show();
    }

    static void time(Context context, LocalTime initial, Consumer<LocalTime> onSelect) {
        new TimePickerDialog(context, (view, hour, minute) ->
                onSelect.accept(LocalTime.of(hour, minute)), initial.getHour(), initial.getMinute(), true).show();
    }
}
