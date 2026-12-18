package pl.training.exercises.m8.ex05_codemod_billing.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;

import pl.training.exercises.m8.ex05_codemod_billing.Billing;
import pl.training.exercises.m8.ex05_codemod_billing.Checkout;
import pl.training.exercises.m8.ex05_codemod_billing.Loyalty;
import pl.training.exercises.m8.ex05_codemod_billing.solution.pricing.PromoCalendar;

/**
 * Rozwiązanie, commit 1 (wynik codemoda, bez ręcznych poprawek): wywołania {@code Billing.charge(a, m, true, false)}
 * zamienione na {@code chargeCaptured(a, m)}, także rozbite na dwie linie. Nietknięte: {@code loyalty.charge}
 * (inna klasa), {@code billing.charge(..., false, false)} (inna kombinacja flag - zgłoszona do ręcznej analizy)
 * i komentarz.
 */
public final class ShopBilling implements Checkout {
    private final Billing billing;
    private final Loyalty loyalty;
    private final PromoCalendar promos;

    private ShopBilling(Billing billing, Loyalty loyalty, PromoCalendar promos) {
        this.billing = billing;
        this.loyalty = loyalty;
        this.promos = promos;
    }

    /** Punkt wejścia używany przez testy – nie zmieniaj sygnatury. */
    public static Checkout create(Billing billing, Loyalty loyalty, Clock clock) {
        return new ShopBilling(billing, loyalty, new PromoCalendar(clock));
    }

    @Override
    public void buy(String account, BigDecimal amount) {
        billing.chargeCaptured(account, amount);
        int points = amount.divide(BigDecimal.TEN, 0, RoundingMode.DOWN).intValue();
        loyalty.charge(account, points, true, false);
    }

    @Override
    public void reserve(String account, BigDecimal amount) {
        billing.charge(account, amount, false, false);
    }

    @Override
    public void renew(String account, BigDecimal amount) {
        // stare API: billing.charge(account, amount, true, false) - komentarz nie jest wywołaniem
        billing.chargeCaptured(account,
                amount);
    }

    @Override
    public boolean promoToday() {
        return promos.isPromoDay();
    }
}
