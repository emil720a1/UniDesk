package ua.edu.duit.utilityhub.currency;

import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import ua.edu.duit.utilityhub.ThemeHelper;

import java.math.BigDecimal;
import java.text.DecimalFormat;

public final class CurrencyActivity extends AppCompatActivity {
    private EditText amountInput;
    private Spinner fromCurrency;
    private Spinner toCurrency;
    private TextView result;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        ThemeHelper.applyBeforeCreate(this);
        super.onCreate(savedInstanceState);
        ThemeHelper.applySystemBars(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(22), dp(18), dp(22), dp(22));

        TextView title = new TextView(this);
        title.setText("Конвертер валют");
        title.setTextSize(24);
        title.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        content.addView(title);

        amountInput = new EditText(this);
        amountInput.setHint("Сума");
        amountInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        amountInput.setSingleLine(true);
        content.addView(amountInput, matchWrap());

        String[] currencies = CurrencyConverter.currencies();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, currencies);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        fromCurrency = new Spinner(this);
        fromCurrency.setAdapter(adapter);
        fromCurrency.setSelection(0);
        content.addView(labeled("З валюти", fromCurrency));

        toCurrency = new Spinner(this);
        toCurrency.setAdapter(adapter);
        toCurrency.setSelection(1);
        content.addView(labeled("У валюту", toCurrency));

        Button convert = new Button(this);
        convert.setText("Конвертувати");
        convert.setOnClickListener(view -> convert());
        content.addView(convert, matchWrap());

        result = new TextView(this);
        result.setTextSize(20);
        result.setGravity(Gravity.CENTER);
        result.setPadding(0, dp(18), 0, dp(8));
        content.addView(result, matchWrap());

        TextView note = new TextView(this);
        note.setText("Навчальні фіксовані курси: 1 USD = 40 UAH, 1 EUR = 43 UAH, 1 PLN = 10 UAH. Не є актуальними ринковими котируваннями.");
        note.setTextSize(12);
        content.addView(note, matchWrap());

        Button back = new Button(this);
        back.setText("Назад до Utility Hub");
        back.setOnClickListener(view -> finish());
        content.addView(back, matchWrap());

        setContentView(content);
        ThemeHelper.applyContentInsets(this);
    }

    private void convert() {
        String raw = amountInput.getText().toString().trim().replace(',', '.');
        if (raw.isEmpty()) {
            amountInput.setError("Введіть суму");
            return;
        }
        try {
            BigDecimal amount = new BigDecimal(raw);
            if (amount.signum() < 0 || amount.precision() > 15) {
                amountInput.setError("Введіть невід’ємну суму до 15 цифр");
                return;
            }
            String from = fromCurrency.getSelectedItem().toString();
            String to = toCurrency.getSelectedItem().toString();
            BigDecimal converted = CurrencyConverter.convert(amount, from, to);
            result.setText(new DecimalFormat("#,##0.00").format(converted) + " " + to);
        } catch (NumberFormatException exception) {
            amountInput.setError("Введіть коректне число");
            Toast.makeText(this, "Сума має бути числом", Toast.LENGTH_SHORT).show();
        }
    }

    private LinearLayout labeled(String label, Spinner spinner) {
        LinearLayout group = new LinearLayout(this);
        group.setOrientation(LinearLayout.VERTICAL);
        TextView text = new TextView(this);
        text.setText(label);
        group.addView(text);
        group.addView(spinner, matchWrap());
        return group;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
