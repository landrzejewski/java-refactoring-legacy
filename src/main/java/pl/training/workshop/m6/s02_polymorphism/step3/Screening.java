package pl.training.workshop.m6.s02_polymorphism.step3;

import pl.training.workshop.m6.s02_polymorphism.ScreeningRow;
import pl.training.workshop.shared.Money;

/**
 * Krok 3: zwięzła forma współczesnej Javy - {@code sealed interface} i rekordy zamiast klasy abstrakcyjnej.
 *
 * <p>Co się zmieniło: baza to interfejs zapieczętowany z metodą {@code fromRow}, a podklasy to rekordy
 * z nazwanymi danymi. Zachowanie trzech metod jest identyczne jak w kroku 2.
 *
 * <p>Co ten krok zmienia poza formą (świadomie, warto to powiedzieć na głos):
 * <ul>
 *   <li>rekordy porównują się po wartości - dwa seanse z tym samym tytułem i czasem są teraz {@code equals};</li>
 *   <li>konstruktory rekordów są publiczne, więc seans da się utworzyć z pominięciem {@code fromRow};</li>
 *   <li>{@code title()}, {@code runtime()} i {@code films()} są publiczne.</li>
 * </ul>
 * Jeśli któraś z tych rzeczy przeszkadza, zostań przy formie z kroku 2 - polimorfizm jest już tam pełny.
 *
 * <p>Koszt zamkniętej hierarchii: {@code switch} po podtypach u klientów jest sprawdzany przez kompilator
 * (patrz {@code S02SolutionTest}), więc czwarty rodzaj seansu psuje kompilację każdego takiego {@code switch}.
 * Kiedy to przesada: gdy od rodzaju zależy jedna metoda, zwykły {@code switch} w niej jest prostszy niż hierarchia.
 */
public sealed interface Screening permits RegularScreening, PremiereScreening, MarathonScreening {
    static Screening fromRow(ScreeningRow row) {
        return switch (row.kind()) {
            case "REGULAR" -> new RegularScreening(row.title(), row.value());
            case "PREMIERE" -> new PremiereScreening(row.title(), row.value());
            case "MARATHON" -> new MarathonScreening(row.title(), row.value());
            default -> throw new IllegalArgumentException("unknown screening kind: " + row.kind());
        };
    }

    String title();

    String label();

    int durationMinutes();

    Money price();
}
