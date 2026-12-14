package ru.cinema.booking.android.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
import ru.cinema.booking.android.model.SeatOption;

final class SeatMap {
    private static final int BLUE = 0xff263c5a;
    private static final int FREE = 0xffe6eff9;
    private static final int OCCUPIED = 0xffdedfe1;
    private static final int CELL_SIZE = 48;

    private final LinearLayout grid;
    private Button selectedButton;

    SeatMap(LinearLayout grid) {
        this.grid = grid;
    }

    void show(List<SeatOption> seats, Consumer<SeatOption> onSelect) {
        Map<Integer, Map<Integer, SeatOption>> rows = new TreeMap<>();
        var columns = new TreeSet<Integer>();
        for (SeatOption seat : seats) {
            rows.computeIfAbsent(seat.rowNumber, key -> new TreeMap<>()).put(seat.seatNumber, seat);
            columns.add(seat.seatNumber);
        }
        var viewport = (HorizontalScrollView) grid.getParent();
        viewport.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View view, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                if (right <= left) return;
                view.removeOnLayoutChangeListener(this);
                int usableWidth = right - left - grid.getPaddingLeft() - grid.getPaddingRight();
                int cellWidth = Math.max(dp(36), Math.min(dp(CELL_SIZE), usableWidth / (columns.size() + 1)));
                addRows(rows, columns, cellWidth, onSelect);
            }
        });
    }

    private void addRows(Map<Integer, Map<Integer, SeatOption>> rows, TreeSet<Integer> columns,
                         int cellWidth, Consumer<SeatOption> onSelect) {
        addScreenLabel();
        for (var entry : rows.entrySet()) {
            var row = new LinearLayout(context());
            row.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL);
            var rowLabel = new TextView(context());
            rowLabel.setText("Ряд\n" + entry.getKey());
            rowLabel.setGravity(Gravity.CENTER);
            row.addView(rowLabel, cellSize(cellWidth));
            for (int number : columns) {
                SeatOption seat = entry.getValue().get(number);
                row.addView(seat == null ? new View(context()) : seatButton(seat, onSelect), cellSize(cellWidth));
            }
            grid.addView(row);
        }
    }

    private void addScreenLabel() {
        var screen = new TextView(context());
        screen.setText("ЭКРАН");
        screen.setGravity(Gravity.CENTER);
        screen.setTextColor(BLUE);
        screen.setBackground(shape(FREE));
        var size = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(28));
        size.bottomMargin = dp(8);
        grid.addView(screen, size);
    }

    private Button seatButton(SeatOption seat, Consumer<SeatOption> onSelect) {
        var button = new Button(context());
        button.setPadding(0, 0, 0, 0);
        button.setMinWidth(0);
        button.setMinHeight(0);
        button.setStateListAnimator(null);
        button.setText(String.valueOf(seat.seatNumber));
        button.setContentDescription(seat + (seat.available ? ", свободно" : ", занято"));
        style(button, seat.available, false);
        button.setEnabled(seat.available);
        if (seat.available) button.setOnClickListener(view -> {
            if (selectedButton != null) style(selectedButton, true, false);
            selectedButton = button;
            style(button, true, true);
            onSelect.accept(seat);
        });
        return button;
    }

    private void style(Button button, boolean available, boolean selected) {
        int fill = selected ? BLUE : available ? FREE : OCCUPIED;
        var background = new InsetDrawable(shape(fill), dp(2));
        button.setBackgroundTintList(null);
        button.setBackground(background);
        button.setTextColor(selected ? Color.WHITE : available ? BLUE : 0xff4b4d51);
        button.setSelected(selected);
    }

    private GradientDrawable shape(int color) {
        var shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(6));
        return shape;
    }

    private LinearLayout.LayoutParams cellSize(int width) {
        return new LinearLayout.LayoutParams(width, dp(CELL_SIZE));
    }

    private Context context() { return grid.getContext(); }

    private int dp(int value) {
        return Math.round(value * context().getResources().getDisplayMetrics().density);
    }
}
