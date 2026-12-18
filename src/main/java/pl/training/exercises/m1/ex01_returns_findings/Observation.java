package pl.training.exercises.m1.ex01_returns_findings;

/** Obserwacje zebrane przy przeglądzie działu zwrotów. Każdą trzeba zamienić na {@link Finding} z rodzajem. */
public enum Observation {
    O1("zwrot jest liczony z ceny katalogowej; regulamin §7 mówi: zwracamy cenę zapłaconą"),
    O2("metoda refund ma pięć parametrów: dwie ceny tego samego typu obok siebie, dwie liczby i flagę damaged"),
    O3("pełny zwrot przez 14 dni od dostawy wynika z ustawy o prawach konsumenta"),
    O4("opłata manipulacyjna 10 zł jest zapisana w refund i drugi raz w treści customerNotice; "
            + "przy ostatniej zmianie opłaty (zgłoszenie SHOP-412) poprawiono tylko jedno miejsce"),
    O5("regułę dla towaru uszkodzonego (pełny zwrot bez limitu dni) zna tylko jedna osoba z działu reklamacji; "
            + "brak testów i dokumentacji");

    private final String text;

    Observation(String text) {
        this.text = text;
    }

    public String text() {
        return text;
    }
}
