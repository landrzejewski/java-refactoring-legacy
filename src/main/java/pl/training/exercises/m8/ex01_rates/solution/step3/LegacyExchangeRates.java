package pl.training.exercises.m8.ex01_rates.solution.step3;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import pl.training.exercises.m8.ex01_rates.solution.ExchangeRates;
import pl.training.exercises.m8.ex01_rates.solution.RateTable;
import pl.training.exercises.m8.ex01_rates.supplier.LegacyRateFeed;

/**
 * Kroki 1-2: stary kod parsowania wydzielony do jednej klasy, bez poprawiania reguł, i schowany za
 * {@link ExchangeRates}. Cała wiedza o starym formacie (średniki, przecinek, kurs za 100 jednostek) jest tylko tutaj.
 * Do usunięcia w kroku 5.
 */
public final class LegacyExchangeRates implements ExchangeRates {

    @Override
    public RateTable current() {
        String[] lines = LegacyRateFeed.download().split("\n");
        LocalDate date = LocalDate.parse(lines[0].substring(lines[0].indexOf(';') + 1).trim());
        Map<String, BigDecimal> plnPerUnit = new HashMap<>();
        for (String line : lines) {
            if (!line.matches("[A-Z]{3};\\d+;.*")) {
                continue;
            }
            String[] cols = line.split(";");
            BigDecimal units = new BigDecimal(cols[1]);
            plnPerUnit.put(cols[0], new BigDecimal(cols[2].replace(',', '.')).divide(units));
        }
        return new RateTable(date, plnPerUnit);
    }
}
