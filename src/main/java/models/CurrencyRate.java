package models;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CurrencyRate(
        String charCode,
        String numCode,
        String name,
        int nominal,
        BigDecimal value,
        BigDecimal vunitRate,
        LocalDate date
) {
}