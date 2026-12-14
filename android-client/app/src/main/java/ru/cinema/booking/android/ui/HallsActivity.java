package ru.cinema.booking.android.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;
import java.util.Map;
import ru.cinema.booking.android.model.Hall;

public class HallsActivity extends ListScreen {
    private ItemAdapter<Hall> adapter;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (!app().isAdmin()) {
            finish();
            return;
        }
        title("Залы");
        hideFilters();
        hidePaging();
        adapter = new ItemAdapter<>(Hall::toString, this::showHall);
        list.setAdapter(adapter);
        addVisible(app().isAdmin(), view -> editHall(null));
        reload();
    }

    @Override protected void reload() {
        swipe.setRefreshing(true);
        request(app().client().api().halls(), (halls, error) -> {
            finishLoading(error);
            if (error == null) {
                adapter.show(halls);
                status.setText("Залов: " + halls.size());
            }
        });
    }

    private void showHall(Hall hall) {
        AlertDialog.Builder dialog = new AlertDialog.Builder(this).setTitle(hall.toString())
                .setNegativeButton("Закрыть", null);
        if (app().isAdmin()) dialog.setItems(new String[]{"Изменить", "Создать места", "Удалить"},
                (d, which) -> {
                    if (which == 0) editHall(hall);
                    else if (which == 1) generateSeats(hall);
                    else deleteHall(hall);
                });
        dialog.show();
    }

    private void generateSeats(Hall hall) {
        LinearLayout form = FormFields.layout(this);
        EditText rows = FormFields.number(form, "Рядов", 5);
        EditText seats = FormFields.number(form, "Мест в ряду", 8);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle("Места для " + hall)
                .setMessage("Создание мест доступно для пустого зала")
                .setView(form).setNegativeButton("Отмена", null)
                .setPositiveButton("Создать", null).create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            try {
                request(app().client().api().generateSeats(hall.id, Map.of(
                        "rows", FormFields.positive(rows), "seatsPerRow", FormFields.positive(seats))),
                        (created, error) -> {
                            if (error != null) { message(error); return; }
                            dialog.dismiss();
                            status.setText("Создано мест: " + created.size());
                        });
            } catch (IllegalArgumentException error) { message(error); }
        }));
        dialog.show();
    }

    private void editHall(Hall hall) {
        LinearLayout form = FormFields.layout(this);
        EditText number = FormFields.number(form, "Номер зала", hall == null ? 0 : hall.number);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(hall == null ? "Новый зал" : "Изменить зал")
                .setView(form).setNegativeButton("Отмена", null)
                .setPositiveButton("Сохранить", null).create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            try {
                Map<String, Integer> values = Map.of("number", FormFields.positive(number));
                request(hall == null ? app().client().api().createHall(values)
                        : app().client().api().updateHall(hall.id, values), (saved, error) -> {
                    if (error != null) { message(error); return; }
                    dialog.dismiss();
                    reload();
                });
            } catch (IllegalArgumentException error) { message(error); }
        }));
        dialog.show();
    }

    private void deleteHall(Hall hall) {
        new AlertDialog.Builder(this).setMessage("Удалить " + hall + "?")
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Удалить", (d, which) -> request(
                        app().client().api().deleteHall(hall.id), (unused, error) -> {
                            if (error != null) message(error); else reload();
                        })).show();
    }
}
