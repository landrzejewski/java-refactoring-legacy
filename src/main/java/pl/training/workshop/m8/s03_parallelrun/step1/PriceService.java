package pl.training.workshop.m8.s03_parallelrun.step1;

import pl.training.workshop.m8.s03_parallelrun.TicketQuery;
import pl.training.workshop.shared.Money;

/**
 * Krok 1: dodanie cienia (Parallel Run). Kandydat liczy na tym samym wejściu, ale klient zawsze
 * dostaje wynik legacy.
 * <p>
 * Co się zmieniło: po wyliczeniu wyniku legacy wołamy kandydata w {@code try/catch}; inny wynik
 * albo wyjątek zwiększa licznik. Co bez zmian: cena dla klienta, także dla 4DX (0.00 z legacy).
 * <p>
 * Koszt: licznik mówi, ŻE coś się różni, ale nie CO i dla jakiego wejścia. Z liczbą 4 nie da się
 * podjąć decyzji o przełączeniu - następny krok zamienia licznik na raport.
 */
public final class PriceService {
    private final LegacyPriceCalculator legacy = new LegacyPriceCalculator();
    private final CandidatePriceCalculator candidate = new CandidatePriceCalculator();
    private int mismatches;

    public Money price(TicketQuery query) {
        Money result = legacy.price(query);
        try {
            if (!candidate.price(query).equals(result)) {
                mismatches++;
            }
        } catch (RuntimeException candidateFailure) { // awaria kandydata nie może przerwać sprzedaży
            mismatches++;
        }
        return result;
    }

    /** Wiemy, ŻE coś się różni, ale nie wiemy CO - licznik to za mało do decyzji. */
    public int mismatches() {
        return mismatches;
    }
}
