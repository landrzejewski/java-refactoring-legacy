package pl.training.workshop.m8.s03_parallelrun.step4;

import pl.training.workshop.m8.s03_parallelrun.TicketQuery;
import pl.training.workshop.shared.Money;

/**
 * Krok 4: przełączenie przez jawny tryb {@link MigrationMode}. Wybór ścieżki w jednym miejscu.
 * <p>
 * Co się zmieniło: konstruktor przyjmuje tryb (domyślnie {@code SHADOW}), {@code price} wybiera
 * ścieżkę instrukcją switch, a dotychczasowe porównanie przeniosło się do metody {@code shadow}
 * (metoda {@code verify} została w nią wchłonięta). Co bez zmian: w trybach LEGACY i SHADOW
 * klient dostaje wynik legacy.
 * <p>
 * Świadoma zmiana: w trybie CANDIDATE 4DX kończy się wyjątkiem zamiast wyceny 0.00, a raport
 * przestaje się zapełniać. LEGACY jest natychmiastowym wycofaniem, dopóki stary kod istnieje.
 */
public final class PriceService {
    private final LegacyPriceCalculator legacy = new LegacyPriceCalculator();
    private final CandidatePriceCalculator candidate = new CandidatePriceCalculator();
    private final MigrationMode mode;
    private final VerificationReport report;

    public PriceService() {
        this(MigrationMode.SHADOW, new VerificationReport());
    }

    public PriceService(MigrationMode mode, VerificationReport report) {
        this.mode = mode;
        this.report = report;
    }

    public Money price(TicketQuery query) {
        return switch (mode) {
            case LEGACY -> legacy.price(query);
            case SHADOW -> shadow(query);
            case CANDIDATE -> candidate.price(query); // cień wyłączony, kandydat autorytatywny
        };
    }

    private Money shadow(TicketQuery query) {
        Money result = legacy.price(query);
        try {
            Money candidatePrice = candidate.price(query);
            report.record(result.equals(candidatePrice)
                    ? new VerificationReport.Agreement(query, result)
                    : new VerificationReport.Divergence(query, result, candidatePrice));
        } catch (RuntimeException failure) {
            report.record(new VerificationReport.CandidateFailure(query, result,
                    failure.getClass().getSimpleName() + ": " + failure.getMessage()));
        }
        return result;
    }
}
