package pl.training.workshop.m2.s01_testdoubles.start;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m2.s01_testdoubles.Checks;
import pl.training.workshop.m2.s01_testdoubles.TicketSale;
import pl.training.workshop.shared.Money;

/**
 * Start: zestaw testów w stylu „wszystko jest mockiem”.
 *
 * <p>Każdy z czterech współpracowników jest zastąpiony wyrażeniem lambda, które dopisuje swoją nazwę do
 * listy {@code calls}. Jedyna asercja porównuje tę listę z oczekiwaną kolejnością wywołań. Test sprawdza
 * więc przebieg rozmowy z współpracownikami (weryfikacja zachowania), a nie jej wynik.
 *
 * <p>Dlaczego to boli:
 * <ul>
 *   <li>test jest kopią implementacji {@code TicketSale.sell} zapisaną innymi słowami; każda zmiana
 *       podziału pracy, nawet poprawna, zmienia listę {@code calls} i daje czerwony test;</li>
 *   <li>żaden obiekt zastępczy nie patrzy na argumenty, więc kwota, karta i treść maila mogą być dowolne;</li>
 *   <li>repozytorium zawsze zwraca {@code "S1"}, niczego nie przechowuje, więc nie da się zapytać,
 *       co zostało zapisane.</li>
 * </ul>
 *
 * <p>Gdzie patrzeć: zanim uruchomisz {@code S01SuiteQualityTest}, przewidź, które z pięciu wersji
 * z {@code Variants} ten zestaw zatrzyma. Potem zastanów się przy każdym współpracowniku, do czego
 * test go naprawdę potrzebuje.
 */
public final class SaleSuite {
    public List<String> run(TicketSale.Factory factory) {
        var checks = new Checks();
        List<String> calls = new ArrayList<>(); // zapis przebiegu rozmowy, a nie jej wyniku
        TicketSale sale = factory.create(
                screeningId -> {
                    calls.add("priceOf");
                    return Money.of("40.00");
                },
                (card, amount) -> {
                    calls.add("charge");
                    return "AUTH-7";
                },
                newSale -> {
                    calls.add("save"); // zapisywana sprzedaż (z kwotą) przepada bez sprawdzenia
                    return "S1";
                },
                (email, text) -> calls.add("send"));

        sale.sell("DIUNA", 2, "4111", "anna@kino.pl");

        // jedyna asercja: lista wywołań; żadna kwota ani treść nie jest porównywana
        checks.equal("kolejność wywołań", List.of("priceOf", "charge", "save", "send"), calls);
        return checks.failures();
    }
}
