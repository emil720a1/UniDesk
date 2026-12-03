package ua.edu.duit.passwordvault.password;

import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import ua.edu.duit.passwordvault.ThemeHelper;

public final class UnlockActivity extends AppCompatActivity {
    private EditText pinInput;
    private String authMode;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        ThemeHelper.applyBeforeCreate(this);
        super.onCreate(savedInstanceState);
        ThemeHelper.applySystemBars(this);
        authMode = getSharedPreferences(SecuritySetupActivity.AUTH_PREFS, MODE_PRIVATE)
                .getString(SecuritySetupActivity.KEY_AUTH_MODE, null);
        if (authMode == null || (SecuritySetupActivity.MODE_PIN.equals(authMode)
                && !PinSecurityHelper.isConfigured(this))) {
            startActivity(new android.content.Intent(this, SecuritySetupActivity.class));
            finish();
            return;
        }

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(22), dp(22), dp(22), dp(22));

        TextView title = new TextView(this);
        title.setText("Розблокувати сховище");
        title.setTextSize(23);
        title.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        content.addView(title);

        if (SecuritySetupActivity.MODE_PIN.equals(authMode)) {
            pinInput = new EditText(this);
            pinInput.setHint("PIN-код");
            pinInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                    | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
            pinInput.setSingleLine(true);
            content.addView(pinInput, matchWrap());

            Button unlock = new Button(this);
            unlock.setText("Розблокувати");
            unlock.setOnClickListener(view -> verifyPin());
            content.addView(unlock, matchWrap());
        } else {
            Button biometric = new Button(this);
            biometric.setText("Підтвердити біометрію");
            biometric.setOnClickListener(view -> authenticateBiometric());
            content.addView(biometric, matchWrap());
        }
        setContentView(content);
        ThemeHelper.applyContentInsets(this);
    }

    private void verifyPin() {
        String pin = pinInput.getText().toString();
        if (!PinSecurityHelper.isValidPin(pin)) {
            pinInput.setError("Введіть PIN із 4–8 цифр");
            return;
        }
        try {
            if (PinSecurityHelper.verifyPin(this, pin)) {
                unlockVault();
            } else {
                pinInput.setError("Неправильний PIN");
                pinInput.setText("");
            }
        } catch (Exception exception) {
            Toast.makeText(this, "Не вдалося перевірити PIN: " + exception.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void authenticateBiometric() {
        int availability = BiometricManager.from(this).canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG);
        if (availability != BiometricManager.BIOMETRIC_SUCCESS) {
            Toast.makeText(this, "Біометрія недоступна. Перевірте налаштування захисту пристрою.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        BiometricPrompt prompt = new BiometricPrompt(this, ContextCompat.getMainExecutor(this),
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                        super.onAuthenticationSucceeded(result);
                        unlockVault();
                    }

                    @Override
                    public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                        super.onAuthenticationError(errorCode, errString);
                        Toast.makeText(UnlockActivity.this, errString, Toast.LENGTH_SHORT).show();
                    }
                });
        BiometricPrompt.PromptInfo info = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Розблокування сховища")
                .setSubtitle("Підтвердіть особу біометрією пристрою")
                .setNegativeButtonText("Скасувати")
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                .build();
        prompt.authenticate(info);
    }

    private void unlockVault() {
        VaultSession.unlock();
        startActivity(new android.content.Intent(this, PasswordVaultActivity.class));
        finish();
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
