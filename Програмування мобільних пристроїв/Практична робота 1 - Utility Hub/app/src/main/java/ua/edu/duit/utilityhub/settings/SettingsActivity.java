package ua.edu.duit.utilityhub.settings;

import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import ua.edu.duit.utilityhub.ThemeHelper;

public final class SettingsActivity extends AppCompatActivity {
    private static final String PREFS = "hub_settings";
    private final ActivityResultLauncher<String[]> imagePicker =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), this::saveImage);

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        ThemeHelper.applyBeforeCreate(this);
        super.onCreate(savedInstanceState);
        ThemeHelper.applySystemBars(this);
        String theme = getSharedPreferences(PREFS, MODE_PRIVATE).getString("theme", "light");

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(22), dp(20), dp(22), dp(20));

        TextView heading = new TextView(this);
        heading.setText("Налаштування Utility Hub");
        heading.setTextSize(22);
        heading.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        content.addView(heading);

        TextView themeLabel = new TextView(this);
        themeLabel.setText("Тема застосунку");
        themeLabel.setTextSize(18);
        themeLabel.setPadding(0, dp(20), 0, dp(4));
        content.addView(themeLabel);

        RadioGroup themes = new RadioGroup(this);
        RadioButton light = new RadioButton(this);
        light.setText("Світла");
        light.setId(1);
        RadioButton dark = new RadioButton(this);
        dark.setText("Темна");
        dark.setId(2);
        themes.addView(light);
        themes.addView(dark);
        themes.check("dark".equals(theme) ? dark.getId() : light.getId());
        themes.setOnCheckedChangeListener((group, checkedId) -> {
            getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                    .putString("theme", checkedId == dark.getId() ? "dark" : "light")
                    .apply();
            recreate();
        });
        content.addView(themes);

        TextView backgroundLabel = new TextView(this);
        backgroundLabel.setText("Фонове зображення");
        backgroundLabel.setTextSize(18);
        backgroundLabel.setPadding(0, dp(20), 0, dp(4));
        content.addView(backgroundLabel);

        Button choose = new Button(this);
        choose.setText("Вибрати зображення");
        choose.setOnClickListener(view -> imagePicker.launch(new String[]{"image/*"}));
        content.addView(choose, matchWrap());

        Button clear = new Button(this);
        clear.setText("Прибрати фонове зображення");
        clear.setOnClickListener(view -> {
            getSharedPreferences(PREFS, MODE_PRIVATE).edit().remove("background_uri").apply();
            Toast.makeText(this, "Фонове зображення прибрано", Toast.LENGTH_SHORT).show();
        });
        content.addView(clear, matchWrap());

        TextView note = new TextView(this);
        note.setText("Зображення вибирається системним файловим вікном. Застосунок зберігає лише дозвіл на читання вибраного файлу.");
        note.setPadding(0, dp(10), 0, 0);
        content.addView(note);

        Button back = new Button(this);
        back.setText("Назад");
        back.setOnClickListener(view -> finish());
        content.addView(back, matchWrap());
        setContentView(content);
        ThemeHelper.applyContentInsets(this);
    }

    private void saveImage(Uri uri) {
        if (uri == null) {
            return;
        }
        try {
            getContentResolver().takePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
            getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                    .putString("background_uri", uri.toString()).apply();
            Toast.makeText(this, "Фон збережено", Toast.LENGTH_SHORT).show();
        } catch (SecurityException exception) {
            Toast.makeText(this, "Не вдалося зберегти доступ до файлу: " + exception.getMessage(),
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
