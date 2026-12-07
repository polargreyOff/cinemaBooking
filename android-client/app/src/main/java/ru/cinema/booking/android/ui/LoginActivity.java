package ru.cinema.booking.android.ui;

import android.content.Intent;
import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Map;
import ru.cinema.booking.android.R;
import ru.cinema.booking.android.model.User;
import ru.cinema.booking.android.net.ApiResult;

public class LoginActivity extends BaseActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (app().user() != null) { openMain(); return; }
        setContentView(R.layout.activity_login);
        Button signIn = findViewById(R.id.signIn);
        signIn.setOnClickListener(view -> login(signIn));
        findViewById(R.id.register).setOnClickListener(view -> register());
        findViewById(R.id.guest).setOnClickListener(view -> {
            app().clearSession();
            openMain();
        });
    }

    private void register() {
        LinearLayout form = FormFields.layout(this);
        EditText name = FormFields.text(form, "Имя", "");
        EditText login = FormFields.text(form, "Логин", "");
        EditText password = FormFields.text(form, "Пароль (от 8 символов)", "");
        password.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle("Регистрация")
                .setView(form).setNegativeButton("Отмена", null)
                .setPositiveButton("Создать", null).create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            try {
                String secret = FormFields.required(password);
                if (secret.length() < 8) throw new IllegalArgumentException("Пароль: минимум 8 символов");
                request(app().client().api().register(Map.of("name", FormFields.required(name),
                        "login", FormFields.required(login), "password", secret)), (user, error) -> {
                    if (error != null) { message(error); return; }
                    dialog.dismiss();
                    ((EditText) findViewById(R.id.login)).setText(user.login);
                    ((TextView) findViewById(R.id.status)).setText("Аккаунт создан. Теперь войдите");
                });
            } catch (IllegalArgumentException error) { message(error); }
        }));
        dialog.show();
    }

    private void login(Button button) {
        EditText login = findViewById(R.id.login);
        EditText password = findViewById(R.id.password);
        String name = login.getText().toString().trim();
        String secret = password.getText().toString();
        TextView status = findViewById(R.id.status);
        if (name.isEmpty() || secret.isEmpty()) {
            status.setText("Введите логин и пароль");
            return;
        }
        button.setEnabled(false);
        status.setText("Выполняется вход…");
        app().run(() -> {
            User user = ApiResult.get(app().client().api().login(Map.of("login", name, "password", secret)));
            ApiResult.get(app().client().api().me());
            return user;
        }, (user, error) -> {
            button.setEnabled(true);
            if (error != null) { status.setText(error.getMessage()); return; }
            password.setText("");
            app().setUser(user);
            openMain();
        });
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
