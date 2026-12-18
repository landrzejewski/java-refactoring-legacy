package pl.training.workshop.m7.s14_contractchange.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Krok 2: "przy okazji" - w jednym ruchu double -> BigDecimal. Ten krok NIE powinien trafić
 * do repozytorium; pokazujemy go, żeby test go złapał.
 *
 * Wygląda na porządki, a zmienia DWIE rzeczy w kontrakcie naraz:
 * - zaokrąglenie połówek: 29.175 jest teraz dokładne i HALF_UP daje 29.18 zamiast 29.17,
 * - format zera: setScale stoi przed max(ZERO), więc dla ujemnej kwoty wygrywa
 *   BigDecimal.ZERO i wynik drukuje się jako "0", a nie "0.00".
 * Pierwszą zmianę można uzasadnić regułą domeny. Druga to czysta regresja: paragon pokaże "Zwrot: 0".
 */
public final class RefundCalculator {
    private static final BigDecimal FEE = new BigDecimal("3.00");

    public String refund(double ticketsPaid, long minutesBeforeStart) {
        BigDecimal refund = BigDecimal.valueOf(ticketsPaid)
                .multiply(share(minutesBeforeStart))
                .subtract(FEE)
                .setScale(2, RoundingMode.HALF_UP)
                .max(BigDecimal.ZERO); // dla kwoty ujemnej zwraca ZERO ze skalą 0, czyli "0"
        return refund.toPlainString();
    }

    private static BigDecimal share(long minutesBeforeStart) {
        if (minutesBeforeStart <= 0) {
            return BigDecimal.ZERO;
        }
        if (minutesBeforeStart >= 24 * 60) {
            return BigDecimal.ONE;
        }
        return new BigDecimal("0.5");
    }
}
