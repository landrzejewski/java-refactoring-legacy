package pl.training.workshop.m7.s14_contractchange.start;

import java.util.Locale;

/**
 * Start: zwrot za anulowaną rezerwację na double, z tą samą arytmetyką, zaokrągleniem
 * i formatem co stary CinemaManager.cancel().
 *
 * Reguła: 24 godziny przed seansem lub wcześniej 100%, później 50%, po starcie 0%;
 * od zwrotu potrącamy 3.00, ale nie schodzimy poniżej zera.
 *
 * Uproszczenie względem legacy: czas przed seansem przychodzi tu jako pełne minuty.
 * Legacy porównuje chwile (now.isBefore(start)), więc anulowanie na mniej niż minutę
 * przed seansem (np. 30 sekund) daje tam 50%, a tutaj, przy minutesBeforeStart = 0, daje 0.00.
 * Granica 24 godzin działa tak samo (legacy obcina toHours(), tu porównujemy z 24 * 60 minut).
 * Scena dotyczy typu pieniędzy, nie czasu, więc tej różnicy nie modeluje.
 *
 * Co jest nie tak: kwoty na double i zaokrąglenie Math.round(x * 100) / 100.0. Dla wartości
 * "na połówce grosza" (np. 29.175) double trzyma liczbę odrobinę mniejszą i zaokrągla w dół.
 * Kusi, żeby "przy okazji" przejść na BigDecimal.
 *
 * Uwaga, co jest kontraktem: nie tylko kwota, ale też FORMAT wyniku - zawsze dwa miejsca
 * po przecinku, np. "0.00". Ten tekst trafia na paragon i do maila.
 */
public final class RefundCalculator {
    public String refund(double ticketsPaid, long minutesBeforeStart) {
        double refund;
        if (minutesBeforeStart <= 0) {
            refund = 0;
        } else if (minutesBeforeStart >= 24 * 60) {
            refund = ticketsPaid;
        } else {
            refund = ticketsPaid * 0.5;
        }
        refund = refund - 3.00;
        if (refund < 0) {
            refund = 0;
        }
        refund = Math.round(refund * 100) / 100.0;
        return String.format(Locale.ROOT, "%.2f", refund);
    }
}
