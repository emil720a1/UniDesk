package ua.edu.duit.passwordvault.password;

import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

import ua.edu.duit.passwordvault.ThemeHelper;

public final class PasswordEditActivity extends AppCompatActivity {
    public static final String EXTRA_ID = "password_id";
    private EditText serviceInput;
    private EditText usernameInput;
    private EditText passwordInput;
    private EditText noteInput;
    private LinearLayout form;
    private String itemId;
    private PasswordRepository repository;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        ThemeHelper.applyBeforeCreate(this);
        super.onCreate(savedInstanceState);
        ThemeHelper.applySystemBars(this);
        if (!VaultSession.isUnlocked()) {
            startActivity(new android.content.Intent(this, UnlockActivity.class));
            finish();
            return;
        }
        VaultSession.touch();
        repository = new PasswordRepository(this);
        itemId = getIntent().getStringExtra(EXTRA_ID);

        form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(16), dp(20), dp(20));

        TextView title = new TextView(this);
        title.setText(itemId == null ? "Новий запис" : "Редагування запису");
        title.setTextSize(22);
        title.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        form.addView(title);

        serviceInput = field("Сервіс / сайт");
        usernameInput = field("Ім’я користувача");
        passwordInput = field("Пароль");
        passwordInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        noteInput = field("Нотатка (необов’язково)");

        Button generate = new Button(this);
        generate.setText("Згенерувати надійний пароль");
        generate.setOnClickListener(view -> {
            passwordInput.setText(PasswordGenerator.generate(20));
            passwordInput.setSelection(passwordInput.length());
        });
        form.addView(generate, matchWrap());

        Button save = new Button(this);
        save.setText("Зберегти зашифровано");
        save.setOnClickListener(view -> save());
        form.addView(save, matchWrap());

        Button cancel = new Button(this);
        cancel.setText("Скасувати");
        cancel.setOnClickListener(view -> finish());
        form.addView(cancel, matchWrap());
        setContentView(form);
        ThemeHelper.applyContentInsets(this);

        if (itemId != null) {
            loadExistingItem();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!VaultSession.isUnlocked()) {
            startActivity(new android.content.Intent(this, UnlockActivity.class));
            finish();
        }
    }

    private EditText field(String hint) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setSingleLine(true);
        formAdd(input);
        return input;
    }

    private void formAdd(EditText input) {
        input.setLayoutParams(matchWrap());
        input.setPadding(dp(8), dp(8), dp(8), dp(8));
        form.addView(input);
    }

    private void loadExistingItem() {
        try {
            List<PasswordItem> items = repository.load();
            for (PasswordItem item : items) {
                if (itemId.equals(item.getId())) {
                    serviceInput.setText(item.getService());
                    usernameInput.setText(item.getUsername());
                    passwordInput.setText(item.getPassword());
                    noteInput.setText(item.getNote());
                    return;
                }
            }
            Toast.makeText(this, "Запис не знайдено", Toast.LENGTH_LONG).show();
            finish();
        } catch (Exception exception) {
            Toast.makeText(this, "Не вдалося відкрити запис: " + exception.getMessage(),
                    Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void save() {
        String service = serviceInput.getText().toString().trim();
        String username = usernameInput.getText().toString().trim();
        String password = passwordInput.getText().toString();
        String note = noteInput.getText().toString().trim();
        if (service.isEmpty()) {
            serviceInput.setError("Введіть назву сервісу");
            return;
        }
        if (service.length() > 80 || username.length() > 120 || note.length() > 300) {
            Toast.makeText(this, "Перевищено допустиму довжину одного з полів",
                    Toast.LENGTH_LONG).show();
            return;
        }
        if (password.length() < 8 || password.length() > 256) {
            passwordInput.setError("Пароль має містити від 8 до 256 символів");
            return;
        }
        try {
            repository.save(itemId, service, username, password, note);
            VaultSession.touch();
            passwordInput.setText("");
            Toast.makeText(this, "Запис зашифровано та збережено", Toast.LENGTH_SHORT).show();
            finish();
        } catch (Exception exception) {
            Toast.makeText(this, "Не вдалося зберегти запис: " + exception.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
