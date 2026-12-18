package pl.training.workshop.m3.s02_similarity.start;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Start: "zDRYowana" opłata. Ktoś zauważył, że opłata rezerwacyjna online (2.00 za bilet) i
 * potrącenie przy zwrocie (3.00 za zwrot) wyglądają tak samo: "stała kwota razy liczba sztuk".
 * Powstała jedna metoda {@link #of} z przełącznikiem {@link Kind}.
 * <p>Problem: to dwie reguły dwóch różnych właścicieli. Opłatę rezerwacyjną ustala sprzedaż online
 * (marketing, promocje), potrącenie ustala regulamin zwrotów (obsługa klienta, prawnik). Zmienią
 * się w różnym czasie i z różnych powodów, a wspólna metoda wiąże je ze sobą.
 * <p>Gdzie patrzeć: parametr {@code units} ma sens tylko dla jednej reguły, więc {@code RefundDesk}
 * podaje sztuczne "1". Przy następnej zmianie jednej z opłat ta metoda dostanie kolejny parametr
 * albo flagę. Tak rośnie fałszywa abstrakcja.
 */
public final class ServiceFee {
    public enum Kind { ONLINE_BOOKING, REFUND }

    private ServiceFee() {
    }

    public static BigDecimal of(Kind kind, int units) {
        // jedna linia, dwie reguły: zmiana kwoty dla jednego rodzaju to edycja wspólnego kodu obu
        BigDecimal perUnit = kind == Kind.ONLINE_BOOKING ? new BigDecimal("2.00") : new BigDecimal("3.00");
        return perUnit.multiply(BigDecimal.valueOf(units)).setScale(2, RoundingMode.HALF_UP);
    }
}
