package ua.edu.duit.utilityhub.currency;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class CurrencyConverter {
    private static final Map<String, BigDecimal> UAH_PER_UNIT;

    static {
        Map<String, BigDecimal> rates = new LinkedHashMap<>();
        rates.put("UAH", new BigDecimal("1"));
        rates.put("USD", new BigDecimal("40.00"));
        rates.put("EUR", new BigDecimal("43.00"));
        rates.put("PLN", new BigDecimal("10.00"));
        UAH_PER_UNIT = Collections.unmodifiableMap(rates);
    }

    private CurrencyConverter() {
    }

    public static BigDecimal convert(BigDecimal amount, String from, String to) {
        BigDecimal fromRate = UAH_PER_UNIT.get(from);
        BigDecimal toRate = UAH_PER_UNIT.get(to);
        if (amount == null || fromRate == null || toRate == null || amount.signum() < 0) {
            throw new IllegalArgumentException("Некоректна сума або валюта.");
        }
        return amount.multiply(fromRate).divide(toRate, 2, RoundingMode.HALF_UP);
    }

    public static String[] currencies() {
        return UAH_PER_UNIT.keySet().toArray(new String[0]);
    }
}
