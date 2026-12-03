package ua.edu.duit.passwordvault.password;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

import ua.edu.duit.passwordvault.ThemeHelper;

public final class PasswordVaultActivity extends AppCompatActivity {
    private LinearLayout itemContainer;
    private PasswordRepository repository;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        ThemeHelper.applyBeforeCreate(this);
        super.onCreate(savedInstanceState);
        ThemeHelper.applySystemBars(this);
        if (!VaultSession.isUnlocked()) {
            goToUnlock();
            return;
        }
        repository = new PasswordRepository(this);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(12), dp(18), dp(12));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(this);
        title.setText("Захищене сховище");
        title.setTextSize(22);
        title.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Button lock = new Button(this);
        lock.setText("Заблокувати");
        lock.setOnClickListener(view -> {
            VaultSession.lock();
            finish();
        });
        header.addView(lock);
        page.addView(header);

        Button add = new Button(this);
        add.setText("Додати запис");
        add.setOnClickListener(view -> {
            VaultSession.touch();
            startActivity(new android.content.Intent(this, PasswordEditActivity.class));
        });
        page.addView(add, matchWrap());

        ScrollView scroll = new ScrollView(this);
        itemContainer = new LinearLayout(this);
        itemContainer.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(itemContainer, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(page);
        ThemeHelper.applyContentInsets(this);
        renderItems();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!VaultSession.isUnlocked()) {
            goToUnlock();
            return;
        }
        VaultSession.touch();
        if (itemContainer != null) {
            renderItems();
        }
    }

    private void renderItems() {
        try {
            itemContainer.removeAllViews();
            List<PasswordItem> items = repository.load();
            if (items.isEmpty()) {
                TextView empty = new TextView(this);
                empty.setText("Сховище порожнє. Додайте перший запис.");
                empty.setGravity(Gravity.CENTER);
                empty.setPadding(0, dp(36), 0, dp(36));
                itemContainer.addView(empty);
                return;
            }
            for (PasswordItem item : items) {
                LinearLayout.LayoutParams itemParams = matchWrap();
                itemParams.bottomMargin = dp(10);
                itemContainer.addView(createItemCard(item), itemParams);
            }
        } catch (Exception exception) {
            Toast.makeText(this, "Не вдалося прочитати зашифроване сховище: "
                    + exception.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private LinearLayout createItemCard(PasswordItem item) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(10), dp(14), dp(10));
        card.setBackgroundColor(resolveColor(com.google.android.material.R.attr.colorSurface, 0xFFFFFFFF));
        TextView service = new TextView(this);
        service.setText(item.getService());
        service.setTextSize(17);
        service.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        card.addView(service);

        TextView username = new TextView(this);
        username.setText(item.getUsername());
        card.addView(username);

        TextView maskedPassword = new TextView(this);
        maskedPassword.setText("••••••••");
        maskedPassword.setContentDescription("Пароль приховано");
        maskedPassword.setPadding(0, dp(4), 0, dp(4));
        card.addView(maskedPassword);

        LinearLayout actions = new LinearLayout(this);
        Button reveal = new Button(this);
        reveal.setText("Показати");
        reveal.setTextSize(11);
        reveal.setOnClickListener(view -> {
            boolean showing = "Показати".contentEquals(reveal.getText());
            maskedPassword.setText(showing ? item.getPassword() : "••••••••");
            maskedPassword.setContentDescription(showing ? "Пароль показано" : "Пароль приховано");
            reveal.setText(showing ? "Приховати" : "Показати");
            VaultSession.touch();
        });
        actions.addView(reveal, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        Button copy = new Button(this);
        copy.setText("Копіювати");
        copy.setTextSize(11);
        copy.setOnClickListener(view -> copyPassword(item.getPassword()));
        actions.addView(copy, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        Button edit = new Button(this);
        edit.setText("Змінити");
        edit.setTextSize(11);
        edit.setOnClickListener(view -> {
            VaultSession.touch();
            startActivity(new android.content.Intent(this, PasswordEditActivity.class)
                    .putExtra(PasswordEditActivity.EXTRA_ID, item.getId()));
        });
        actions.addView(edit, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        Button delete = new Button(this);
        delete.setText("Видалити");
        delete.setTextSize(11);
        delete.setOnClickListener(view -> confirmDelete(item));
        actions.addView(delete, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        card.addView(actions);
        return card;
    }

    private void copyPassword(String password) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null) {
            Toast.makeText(this, "Буфер обміну недоступний", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipData clip = ClipData.newPlainText("password", password);
        clipboard.setPrimaryClip(clip);
        VaultSession.touch();
        Toast.makeText(this, "Пароль скопійовано; буфер буде очищено за 30 секунд",
                Toast.LENGTH_SHORT).show();
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (clipboard.hasPrimaryClip()
                    && clipboard.getPrimaryClipDescription() != null
                    && clipboard.getPrimaryClipDescription().hasMimeType("text/plain")
                    && clipboard.getPrimaryClip().getItemCount() > 0
                    && password.contentEquals(clipboard.getPrimaryClip().getItemAt(0).coerceToText(this))) {
                clipboard.setPrimaryClip(ClipData.newPlainText("", ""));
            }
        }, 30_000L);
    }

    private void confirmDelete(PasswordItem item) {
        new AlertDialog.Builder(this)
                .setTitle("Видалити запис?")
                .setMessage("Запис «" + item.getService() + "» буде видалено зі сховища.")
                .setNegativeButton("Скасувати", null)
                .setPositiveButton("Видалити", (dialog, which) -> {
                    try {
                        repository.delete(item.getId());
                        VaultSession.touch();
                        renderItems();
                    } catch (Exception exception) {
                        Toast.makeText(this, "Не вдалося видалити запис: " + exception.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                })
                .show();
    }

    private void goToUnlock() {
        startActivity(new android.content.Intent(this, UnlockActivity.class));
        finish();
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

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
