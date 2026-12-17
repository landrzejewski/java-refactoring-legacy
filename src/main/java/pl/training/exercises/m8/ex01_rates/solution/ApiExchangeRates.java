package pl.training.exercises.m8.ex01_rates.solution;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import pl.training.exercises.m8.ex01_rates.supplier.RatesApiClient;

/** Nowa implementacja: tłumaczy odpowiedź nowego dostawcy na {@link RateTable}. */
public final class ApiExchangeRates implements ExchangeRates {

    private final RatesApiClient client;

    public ApiExchangeRates(RatesApiClient client) {
        this.client = client;
    }

    @Override
    public RateTable current() {
        RatesApiClient.RatesResponse response = client.latest();
        Map<String, BigDecimal> plnPerUnit = new HashMap<>();
        for (RatesApiClient.Rate rate : response.rates()) {
            plnPerUnit.put(rate.currency(), rate.plnPerUnit());
        }
        return new RateTable(response.effectiveDate(), plnPerUnit);
    }
}
