package services;

import data.DbManager;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class CurrencyService {
    public static BigDecimal convert(String fromCurrency, BigDecimal amount, String toCurrency, LocalDate date)
    {
        BigDecimal fromRate = getRate(fromCurrency.toUpperCase(), date);
        BigDecimal toRate = getRate(toCurrency.toUpperCase(), date);

        return amount.multiply(fromRate).divide(toRate,4,RoundingMode.HALF_UP);
    }

    private static BigDecimal getRate(String currency, LocalDate date)
    {
        // Т.к. рубль в БД не хранится
        if (currency.equals("RUB"))
            return BigDecimal.ONE;

        return DbManager.getRateFromDb(currency, date);
    }
}