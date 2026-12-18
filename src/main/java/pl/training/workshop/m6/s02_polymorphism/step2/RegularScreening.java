package pl.training.workshop.m6.s02_polymorphism.step2;

import pl.training.workshop.shared.Money;

/**
 * Krok 2: podklasa dla zwykłego seansu - gałęzie REGULAR przeniesione ze {@code switch}.
 * Czas seansu to film plus 20 minut reklam; pole nazywa się {@code runtime}, a nie {@code value}.
 */
public final class RegularScreening extends Screening {
    private final int runtime;

    RegularScreening(String title, int runtime) {
        super(title);
        this.runtime = runtime;
    }

    @Override
    public String label() {
        return title();
    }

    @Override
    public int durationMinutes() {
        return 20 + runtime;
    }

    @Override
    public Money price() {
        return Money.of("25.00");
    }
}
