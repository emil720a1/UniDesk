package ua.edu.duit.utilityhub.currency;

import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;

public class CurrencyConverterTest {
    @Test
    public void convertsBetweenCurrenciesUsingUahAsBase() {
        assertEquals(new BigDecimal("4000.00"),
                CurrencyConverter.convert(new BigDecimal("100"), "USD", "UAH"));
        assertEquals(new BigDecimal("23.26"),
                CurrencyConverter.convert(new BigDecimal("1000"), "UAH", "EUR"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNegativeAmounts() {
        CurrencyConverter.convert(new BigDecimal("-1"), "UAH", "USD");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsUnknownCurrency() {
        CurrencyConverter.convert(new BigDecimal("10"), "UAH", "GBP");
    }
}
