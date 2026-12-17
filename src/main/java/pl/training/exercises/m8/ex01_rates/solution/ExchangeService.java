package pl.training.exercises.m8.ex01_rates.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

import pl.training.exercises.m8.ex01_rates.CurrencyDesk;
import pl.training.exercises.m8.ex01_rates.supplier.RatesApiClient;

/** Stan po kroku 5: usługa zna tylko abstrakcję {@link ExchangeRates}; stara implementacja i przełącznik zniknęły. */
public class ExchangeService implements CurrencyDesk {

    private static final int MONEY_SCALE = 2;
    private static final int RATE_SCALE = 4;

    private final ExchangeRates rates;

    public ExchangeService() {
        this(new ApiExchangeRates(new RatesApiClient()));
    }

    public ExchangeService(ExchangeRates rates) {
        this.rates = rates;
    }

    @Override
    public BigDecimal convert(BigDecimal amount, String from, String to) {
        if (from.equals(to)) {
            return amount.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        }
        RateTable table = rates.current();
        return amount.multiply(table.plnPer(from)).divide(table.plnPer(to), MONEY_SCALE, RoundingMode.HALF_UP);
    }

    @Override
    public String quote(String from, String to) {
        RateTable table = rates.current();
        BigDecimal rate = table.plnPer(from).divide(table.plnPer(to), RATE_SCALE, RoundingMode.HALF_UP);
        return "1 " + from + " = " + rate + " " + to;
    }

    @Override
    public String board() {
        RateTable table = rates.current();
        StringBuilder board = new StringBuilder("Kursy srednie z dnia " + table.date() + " (PLN za 1 jednostke)\n");
        for (Map.Entry<String, BigDecimal> rate : table.plnPerUnit().entrySet()) {
            board.append(rate.getKey()).append(" ")
                    .append(rate.getValue().setScale(RATE_SCALE, RoundingMode.HALF_UP).toPlainString()).append("\n");
        }
        return board.toString();
    }
}
