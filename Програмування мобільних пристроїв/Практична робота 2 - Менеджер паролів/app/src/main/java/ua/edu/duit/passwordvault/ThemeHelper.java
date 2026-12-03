package ua.edu.duit.passwordvault;

import android.app.Activity;
import android.content.Context;
import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public final class ThemeHelper {
    private static final String PREFS = "hub_settings";

    private ThemeHelper() {
    }

    public static String selectedTheme(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString("theme", "light");
    }

    public static void applyBeforeCreate(Activity activity) {
        activity.setTheme("dark".equals(selectedTheme(activity))
                ? R.style.Theme_PasswordVault_Dark : R.style.Theme_PasswordVault_Light);
    }

    public static void applySystemBars(Activity activity) {
        boolean dark = "dark".equals(selectedTheme(activity));
        activity.getWindow().setStatusBarColor(dark ? 0xFF121719 : 0xFFFFFFFF);
        activity.getWindow().getDecorView().setSystemUiVisibility(
                dark ? 0 : android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        activity.getWindow().setNavigationBarColor(dark ? 0xFF121719 : 0xFFFFFFFF);
    }

    public static void applyContentInsets(Activity activity) {
        View content = activity.findViewById(android.R.id.content);
        if (!(content instanceof android.view.ViewGroup) || ((android.view.ViewGroup) content).getChildCount() == 0) {
            return;
        }
        View root = ((android.view.ViewGroup) content).getChildAt(0);
        int left = root.getPaddingLeft();
        int top = root.getPaddingTop();
        int right = root.getPaddingRight();
        int bottom = root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(left + bars.left, top + bars.top, right + bars.right, bottom + bars.bottom);
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(root);
    }
}
