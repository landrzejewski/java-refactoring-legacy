package pl.training.workshop.m7.s14_contractchange.step3;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Krok 3 (rozwiązanie): świadoma decyzja zamiast "przy okazji".
 *
 * Co się zmieniło względem kroku 2: max(ZERO) stoi przed setScale(2), więc zero znów
 * drukuje się jako "0.00". Format to kontrakt (paragony, maile) i nikt nie zgodził się go zmienić.
 *
 * Co świadomie zostaje zmienione względem start: HALF_UP na dokładnej wartości BigDecimal.
 * Różnicę groszową (64.35 anulowane 2 godziny przed seansem: 29.18 zamiast 29.17) uzgodniono
 * z księgowością i zatwierdzono jako ZMIANĘ KONTRAKTU w osobnym commicie. S14ContractTest
 * ma dla niej jawne, nowe oczekiwanie.
 *
 * Pułapka: BigDecimal.valueOf(double), a nie new BigDecimal(double). Konstruktor wziąłby
 * binarne rozwinięcie 64.3499999... i zaokrąglił inaczej.
 */
public final class RefundCalculator {
    private static final BigDecimal FEE = new BigDecimal("3.00");

    public String refund(double ticketsPaid, long minutesBeforeStart) {
        BigDecimal refund = BigDecimal.valueOf(ticketsPaid)
                .multiply(share(minutesBeforeStart))
                .subtract(FEE)
                .max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP); // po max(): zero też ma skalę 2, czyli "0.00"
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
