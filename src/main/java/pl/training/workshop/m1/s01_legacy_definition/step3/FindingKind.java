package pl.training.workshop.m1.s01_legacy_definition.step3;

/**
 * Rodzaj ustalenia z tabeli slajdu 1.1 („Defekt, zapach kodu, dług techniczny, ryzyko”). Każdy rodzaj
 * wymaga innego postępowania - dlatego ocena „ten kod jest zły” nie wystarcza do decyzji.
 */
public enum FindingKind {
    /** Zachowanie niezgodne z wymaganiem. */
    DEFECT("naprawa i test odtwarzający błąd"),
    /** Cecha kodu, która może wskazywać problem projektowy. */
    SMELL("analiza w kontekście planowanych zmian"),
    /** Struktura podnosząca koszt przyszłych zmian. */
    DEBT("spłata, ograniczenie albo tolerancja"),
    /** Zdarzenie, które może przynieść szkodę. */
    RISK("ocena prawdopodobieństwa i skutków"),
    /** Warunek, na który zespół nie ma wpływu. */
    CONSTRAINT("izolacja, negocjacja albo migracja");

    private final String handling;

    FindingKind(String handling) {
        this.handling = handling;
    }

    /** Postępowanie właściwe dla rodzaju (kolumna „Postępowanie” ze slajdu). */
    public String handling() {
        return handling;
    }
}
