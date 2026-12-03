package ua.edu.duit.passwordvault.password;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import java.util.concurrent.Executor;

import ua.edu.duit.passwordvault.ThemeHelper;

public final class SecuritySetupActivity extends AppCompatActivity {
    static final String AUTH_PREFS = "vault_settings";
    static final String KEY_AUTH_MODE = "auth_mode";
    static final String MODE_PIN = "pin";
    static final String MODE_BIOMETRIC = "biometric";

    private EditText pinInput;
    private EditText confirmInput;
    private RadioGroup authChoices;
    private Button setupButton;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        ThemeHelper.applyBeforeCreate(this);
        super.onCreate(savedInstanceState);
        ThemeHelper.applySystemBars(this);
        if (PinSecurityHelper.isConfigured(this)
                || getSharedPreferences(AUTH_PREFS, MODE_PRIVATE).contains(KEY_AUTH_MODE)) {
            openUnlock();
            return;
        }

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(22), dp(18), dp(22), dp(22));

        TextView title = new TextView(this);
        title.setText("Налаштуйте захист сховища");
        title.setTextSize(23);
        title.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        content.addView(title);

        TextView explanation = new TextView(this);
        explanation.setText("Оберіть PIN-код або біометрію пристрою. PIN зберігається лише як salted PBKDF2-хеш.");
        explanation.setPadding(0, dp(8), 0, dp(12));
        content.addView(explanation);

        authChoices = new RadioGroup(this);
        RadioButton pinOption = new RadioButton(this);
        pinOption.setId(View.generateViewId());
        pinOption.setText("PIN-код (4–8 цифр)");
        RadioButton biometricOption = new RadioButton(this);
        biometricOption.setId(View.generateViewId());
        biometricOption.setText("Біометрія пристрою");
        authChoices.addView(pinOption);
        authChoices.addView(biometricOption);
        authChoices.check(pinOption.getId());
        content.addView(authChoices);

        pinInput = new EditText(this);
        pinInput.setHint("Новий PIN");
        pinInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pinInput.setSingleLine(true);
        content.addView(pinInput, matchWrap());

        confirmInput = new EditText(this);
        confirmInput.setHint("Підтвердіть PIN");
        confirmInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        confirmInput.setSingleLine(true);
        content.addView(confirmInput, matchWrap());

        setupButton = new Button(this);
        setupButton.setText("Зберегти PIN");
        setupButton.setOnClickListener(view -> setupSelectedMethod());
        content.addView(setupButton, matchWrap());

        authChoices.setOnCheckedChangeListener((group, checkedId) -> {
            boolean pinSelected = checkedId == pinOption.getId();
            pinInput.setVisibility(pinSelected ? View.VISIBLE : View.GONE);
            confirmInput.setVisibility(pinSelected ? View.VISIBLE : View.GONE);
            setupButton.setText(pinSelected ? "Зберегти PIN" : "Увімкнути біометрію");
        });

        TextView localNotice = new TextView(this);
        localNotice.setText("Дані залишаються на пристрої. Доступ до сховища закривається після 5 хвилин бездіяльності.");
        localNotice.setPadding(0, dp(12), 0, 0);
        content.addView(localNotice);
        setContentView(content);
        ThemeHelper.applyContentInsets(this);
    }

    private void setupSelectedMethod() {
        RadioButton selected = findViewById(authChoices.getCheckedRadioButtonId());
        if (selected == null || selected.getText().toString().startsWith("PIN")) {
            String pin = pinInput.getText().toString();
            if (!PinSecurityHelper.isValidPin(pin)) {
                pinInput.setError("PIN має містити 4–8 цифр");
                return;
            }
            if (!pin.equals(confirmInput.getText().toString())) {
                confirmInput.setError("PIN-коди не збігаються");
                return;
            }
            try {
                PinSecurityHelper.setPin(this, pin);
                completeSetup(MODE_PIN);
            } catch (Exception exception) {
                showError("Не вдалося налаштувати PIN", exception);
            }
            return;
        }

        int availability = BiometricManager.from(this).canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG);
        if (availability != BiometricManager.BIOMETRIC_SUCCESS) {
            Toast.makeText(this, "На пристрої спершу потрібно зареєструвати біометрію. Оберіть PIN або налаштуйте відбиток у системних параметрах.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        authenticateBiometric(true);
    }

    private void authenticateBiometric(boolean setup) {
        Executor executor = ContextCompat.getMainExecutor(this);
        BiometricPrompt prompt = new BiometricPrompt(this, executor,
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                        super.onAuthenticationSucceeded(result);
                        if (setup) {
                            completeSetup(MODE_BIOMETRIC);
                        } else {
                            unlockVault();
                        }
                    }

                    @Override
                    public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                        super.onAuthenticationError(errorCode, errString);
                        Toast.makeText(SecuritySetupActivity.this, errString, Toast.LENGTH_SHORT).show();
                    }
                });
        BiometricPrompt.PromptInfo info = new BiometricPrompt.PromptInfo.Builder()
                .setTitle(setup ? "Підтвердіть біометрію" : "Розблокування сховища")
                .setSubtitle("Підтвердіть особу біометрією пристрою")
                .setNegativeButtonText("Скасувати")
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                .build();
        prompt.authenticate(info);
    }

    private void completeSetup(String mode) {
        getSharedPreferences(AUTH_PREFS, MODE_PRIVATE).edit()
                .putString(KEY_AUTH_MODE, mode)
                .putBoolean("setup_complete", true)
                .apply();
        unlockVault();
    }

    private void openUnlock() {
        startActivity(new android.content.Intent(this, UnlockActivity.class));
        finish();
    }

    private void unlockVault() {
        VaultSession.unlock();
        startActivity(new android.content.Intent(this, PasswordVaultActivity.class));
        finish();
    }

    private void showError(String action, Exception exception) {
        Toast.makeText(this, action + ": " + exception.getMessage(), Toast.LENGTH_LONG).show();
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
