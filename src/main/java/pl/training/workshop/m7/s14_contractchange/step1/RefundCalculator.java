package pl.training.workshop.m7.s14_contractchange.step1;

import java.util.Locale;

/**
 * Krok 1: czysta refaktoryzacja - Extract Method share() dla progów czasowych.
 *
 * Co się zmieniło: łańcuch if/else wybierający udział (0, 1.0 albo 0.5) trafił do share(),
 * a refund() liczy jedno wyrażenie ticketsPaid * share - 3.00.
 *
 * Bez zmian: nadal double, ta sama kolejność działań, to samo zaokrąglenie i format.
 * x * 1.0 == x i x * 0.5 to to samo działanie co w start, więc wynik jest identyczny co do bitu.
 * To jest refaktoryzacja: klient nie zobaczy żadnej różnicy.
 */
public final class RefundCalculator {
    public String refund(double ticketsPaid, long minutesBeforeStart) {
        double refund = ticketsPaid * share(minutesBeforeStart) - 3.00;
        if (refund < 0) {
            refund = 0;
        }
        refund = Math.round(refund * 100) / 100.0;
        return String.format(Locale.ROOT, "%.2f", refund);
    }

    private static double share(long minutesBeforeStart) {
        if (minutesBeforeStart <= 0) {
            return 0;
        }
        if (minutesBeforeStart >= 24 * 60) {
            return 1.0;
        }
        return 0.5;
    }
}
