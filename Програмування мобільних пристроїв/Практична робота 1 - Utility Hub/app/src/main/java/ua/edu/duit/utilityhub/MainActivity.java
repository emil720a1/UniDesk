package ua.edu.duit.utilityhub;

import android.content.SharedPreferences;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import ua.edu.duit.utilityhub.settings.SettingsActivity;

import java.io.InputStream;

public final class MainActivity extends AppCompatActivity {
    private static final String PREFS = "hub_settings";
    private String appliedTheme;
    private TextView pageLabel;
    private LinearLayout root;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        appliedTheme = getSharedPreferences(PREFS, MODE_PRIVATE).getString("theme", "light");
        setTheme("dark".equals(appliedTheme)
                ? R.style.Theme_UtilityHub_Dark : R.style.Theme_UtilityHub_Light);
        super.onCreate(savedInstanceState);
        ThemeHelper.applySystemBars(this);
        buildScreen();
        applySavedBackground();
    }

    @Override
    protected void onResume() {
        super.onResume();
        String theme = getSharedPreferences(PREFS, MODE_PRIVATE).getString("theme", "light");
        if (!theme.equals(appliedTheme)) {
            recreate();
            return;
        }
        applySavedBackground();
    }

    private void buildScreen() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(resolveColor(android.R.attr.colorBackground, 0xFFF5F7F8));

        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setPadding(dp(18), dp(12), dp(12), dp(8));
        TextView title = new TextView(this);
        title.setText(R.string.app_name);
        title.setTextSize(22);
        title.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        title.setTextColor(resolveColor(android.R.attr.textColorPrimary, 0xFF182126));
        toolbar.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        Button settings = new Button(this);
        settings.setText("Налаштування");
        settings.setOnClickListener(view ->
                startActivity(new android.content.Intent(this, SettingsActivity.class)));
        toolbar.addView(settings, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(toolbar);

        ViewPager2 pager = new ViewPager2(this);
        pager.setAdapter(new GridPagesAdapter(this));
        root.addView(pager, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        pageLabel = new TextView(this);
        pageLabel.setGravity(Gravity.CENTER);
        pageLabel.setPadding(0, dp(8), 0, dp(14));
        pageLabel.setTextColor(resolveColor(android.R.attr.textColorPrimary, 0xFF182126));
        pageLabel.setText(getString(R.string.page_indicator, 1, 2));
        root.addView(pageLabel);
        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                pageLabel.setText(getString(R.string.page_indicator, position + 1, 2));
            }
        });
        setContentView(root);
        ThemeHelper.applyContentInsets(this);
    }

    private void applySavedBackground() {
        SharedPreferences preferences = getSharedPreferences(PREFS, MODE_PRIVATE);
        String uriText = preferences.getString("background_uri", null);
        if (root == null) {
            return;
        }
        if (uriText == null) {
            root.setBackgroundColor(resolveColor(android.R.attr.colorBackground, 0xFFF5F7F8));
            return;
        }
        try (InputStream input = getContentResolver().openInputStream(Uri.parse(uriText))) {
            if (input == null) {
                throw new IllegalStateException("Не вдалося відкрити вибране зображення.");
            }
            BitmapDrawable drawable = new BitmapDrawable(getResources(), BitmapFactory.decodeStream(input));
            drawable.setGravity(Gravity.FILL);
            root.setBackground(drawable);
        } catch (Exception exception) {
            preferences.edit().remove("background_uri").apply();
            android.widget.Toast.makeText(this, "Не вдалося завантажити фон: " + exception.getMessage(),
                    android.widget.Toast.LENGTH_LONG).show();
        }
    }

    private int resolveColor(int attribute, int fallback) {
        android.util.TypedValue value = new android.util.TypedValue();
        if (!getTheme().resolveAttribute(attribute, value, true)) {
            return fallback;
        }
        if (value.resourceId != 0) {
            return getResources().getColorStateList(value.resourceId, getTheme()).getDefaultColor();
        }
        return value.data;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
