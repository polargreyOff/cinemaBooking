package ru.cinema.booking.android.ui;

import android.content.Context;
import android.text.InputType;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import java.util.List;

public final class FormFields {
    private FormFields() {}

    public static LinearLayout layout(Context context) {
        LinearLayout form = new LinearLayout(context);
        form.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * context.getResources().getDisplayMetrics().density);
        form.setPadding(pad, 0, pad, 0);
        return form;
    }

    public static EditText text(LinearLayout form, String hint, String initial) {
        EditText field = new EditText(form.getContext());
        field.setHint(hint);
        field.setSingleLine(true);
        field.setText(initial == null ? "" : initial);
        form.addView(field, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return field;
    }

    public static EditText number(LinearLayout form, String hint, int initial) {
        EditText field = text(form, hint, initial == 0 ? "" : String.valueOf(initial));
        field.setInputType(InputType.TYPE_CLASS_NUMBER);
        return field;
    }

    public static <T> Spinner choices(LinearLayout form, List<T> values) {
        Spinner spinner = new Spinner(form.getContext());
        spinner.setAdapter(new ArrayAdapter<>(form.getContext(),
                android.R.layout.simple_spinner_dropdown_item, values));
        form.addView(spinner);
        return spinner;
    }

    public static String required(EditText field) {
        String value = field.getText().toString().trim();
        if (value.isEmpty()) throw new IllegalArgumentException("Заполните поле «" + field.getHint() + "»");
        return value;
    }

    public static int positive(EditText field) {
        try {
            int value = Integer.parseInt(required(field));
            if (value > 0) return value;
        } catch (NumberFormatException ignored) { }
        throw new IllegalArgumentException("Введите положительное число: " + field.getHint());
    }
}
