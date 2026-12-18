package pl.training.workshop.m3.s04_drytests.step2;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m3.s04_drytests.TicketPrice;

/**
 * Krok 2 (rozwiązanie): oczekiwana cena wpisana jawnie, policzona ręcznie z regulaminu, na przykład
 * student na porannym 3D: 32.00 minus 25% to 24.00, minus 5.00 za poranek to 19.00. Kopia algorytmu
 * ({@code expectedFromTariff}) usunięta (Change Signature, Safe Delete).
 * <p>Co zostaje wspólne: helper {@link #check}. Fabryka przypadku i format komunikatu to dobre DRY w
 * testach. Powtarzać się nie powinna wiedza o tym, co jest poprawne, a ta pochodzi teraz z
 * regulaminu, nie z kodu.
 * <p>Efekt: specyfikacja znów jest niezależną wyrocznią. Z błędną zniżką studencką zgłasza dokładnie
 * jeden przypadek z oczekiwaną i faktyczną kwotą. Koszt: przy zmianie cennika kwoty w przykładach
 * trzeba przeliczyć ręcznie, i to jest zamierzone.
 */
public final class TicketPriceSpecs {
    public List<String> run(TicketPrice price) {
        List<String> failures = new ArrayList<>();
        check(price, "normalny na wieczornym IMAX", "IMAX", "NORMAL", LocalTime.of(20, 0), "40.00", failures);
        check(price, "student na porannym 3D", "3D", "STUDENT", LocalTime.of(11, 0), "19.00", failures);
        check(price, "senior na wieczornym 2D", "2D", "SENIOR", LocalTime.of(18, 0), "17.50", failures);
        check(price, "dziecko na porannym 2D", "2D", "CHILD", LocalTime.of(10, 0), "10.00", failures);
        return failures;
    }

    private void check(TicketPrice price, String example, String format, String type, LocalTime start,
                       String expected, List<String> failures) {
        BigDecimal actual = price.of(format, type, start);
        if (actual.compareTo(new BigDecimal(expected)) != 0) {
            failures.add(example + ": oczekiwano " + expected + ", jest " + actual);
        }
    }
}
