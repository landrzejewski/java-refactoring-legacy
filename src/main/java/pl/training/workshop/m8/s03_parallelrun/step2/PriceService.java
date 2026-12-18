package pl.training.workshop.m8.s03_parallelrun.step2;

import pl.training.workshop.m8.s03_parallelrun.TicketQuery;
import pl.training.workshop.shared.Money;

/**
 * Krok 2: licznik zastąpiony raportem (Extract Method {@code verify} + typowane zdarzenia).
 * <p>
 * Co się zmieniło: {@code verify} zwraca jedno ze zdarzeń {@link VerificationReport} - zgodność,
 * rozbieżność z obiema cenami albo awarię kandydata z komunikatem - a {@code price} tylko je
 * zapisuje. Raport można podać w konstruktorze, więc test (albo monitoring) go odczyta.
 * Co bez zmian: klient nadal dostaje wynik legacy.
 * <p>
 * Raport jest dowodem do decyzji: widać w nim dane wejściowe i oba wyniki, a nie samą liczbę.
 */
public final class PriceService {
    private final LegacyPriceCalculator legacy = new LegacyPriceCalculator();
    private final CandidatePriceCalculator candidate = new CandidatePriceCalculator();
    private final VerificationReport report;

    public PriceService() {
        this(new VerificationReport());
    }

    public PriceService(VerificationReport report) {
        this.report = report;
    }

    public Money price(TicketQuery query) {
        Money result = legacy.price(query);
        report.record(verify(query, result));
        return result;
    }

    private VerificationReport.Verification verify(TicketQuery query, Money legacyPrice) {
        try {
            Money candidatePrice = candidate.price(query);
            return legacyPrice.equals(candidatePrice)
                    ? new VerificationReport.Agreement(query, legacyPrice)
                    : new VerificationReport.Divergence(query, legacyPrice, candidatePrice);
        } catch (RuntimeException failure) {
            return new VerificationReport.CandidateFailure(query, legacyPrice,
                    failure.getClass().getSimpleName() + ": " + failure.getMessage());
        }
    }
}
